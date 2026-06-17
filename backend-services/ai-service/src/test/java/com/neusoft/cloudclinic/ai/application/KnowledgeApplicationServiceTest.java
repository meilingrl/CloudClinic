package com.neusoft.cloudclinic.ai.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.ai.domain.AiScenario;
import com.neusoft.cloudclinic.ai.domain.EmbeddingJobStatus;
import com.neusoft.cloudclinic.ai.dto.KnowledgeDocumentImportRequest;
import com.neusoft.cloudclinic.ai.repository.EmbeddingJobRepository;
import com.neusoft.cloudclinic.ai.repository.KnowledgeChunkRepository;
import com.neusoft.cloudclinic.ai.repository.KnowledgeDocumentRepository;
import com.neusoft.cloudclinic.ai.repository.VectorIndexMetadataRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({KnowledgeApplicationService.class, ObjectMapper.class})
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:knowledge-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class KnowledgeApplicationServiceTest {

    @Autowired
    private KnowledgeApplicationService service;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

    @Autowired
    private KnowledgeChunkRepository chunkRepository;

    @Autowired
    private EmbeddingJobRepository embeddingJobRepository;

    @Autowired
    private VectorIndexMetadataRepository vectorIndexRepository;

    @Test
    void importDocumentCreatesVersionAndChunks() {
        var first = service.importDocument(new KnowledgeDocumentImportRequest("咳嗽分诊知识",
                AiScenario.TRIAGE, "MANUAL", "kb:cough", "v1", List.of("咳嗽", "呼吸内科"),
                "咳嗽三天建议呼吸内科评估。\n持续高热需要提高紧急程度。"));
        var second = service.importDocument(new KnowledgeDocumentImportRequest("咳嗽分诊知识更新",
                AiScenario.TRIAGE, "MANUAL", "kb:cough", "v2", List.of("咳嗽"),
                "咳嗽伴胸痛需要医生快速评估。"));

        assertThat(first.knowledgeVersion()).isEqualTo(1);
        assertThat(second.knowledgeVersion()).isEqualTo(2);
        assertThat(service.documents(null, "kb:cough")).extracting("knowledgeVersion")
                .containsExactly(2, 1);
        assertThat(first.chunkCount()).isEqualTo(2);
    }

    @Test
    void documentEnabledFlagControlsRetrieval() {
        var document = importAndIndex("kb:disable", "咳嗽三天建议呼吸内科评估。");

        assertThat(service.query(AiScenario.TRIAGE, "咳嗽", 3).hit()).isTrue();

        service.setDocumentEnabled(document.id(), false);

        var missed = service.query(AiScenario.TRIAGE, "咳嗽", 3);
        assertThat(missed.hit()).isFalse();
        assertThat(missed.warnings()).contains("RAG_MISSED");
    }

    @Test
    void embeddingJobCompletesAndWritesChunkAndIndexMetadata() {
        var document = service.importDocument(new KnowledgeDocumentImportRequest("处方知识",
                AiScenario.PRESCRIPTION_REVIEW, "MANUAL", "kb:rx", "v1", List.of("过敏史"),
                "处方审核必须核对过敏史。"));
        var job = service.createEmbeddingJob(document.id());
        var completed = service.executeEmbeddingJob(job.jobNo());

        assertThat(completed.status()).isEqualTo(EmbeddingJobStatus.COMPLETED);
        assertThat(completed.chunkCount()).isEqualTo(1);
        assertThat(chunkRepository.findByDocumentIdOrderBySequenceNoAsc(document.id()))
                .allSatisfy(chunk -> {
                    assertThat(chunk.getEmbeddingJson()).isNotBlank();
                    assertThat(chunk.getIndexVersion()).isEqualTo(completed.indexVersion());
                });
        assertThat(vectorIndexRepository.findByIndexVersion(completed.indexVersion())).isPresent();
        assertThat(embeddingJobRepository.findByJobNo(job.jobNo())).isPresent();
    }

    @Test
    void ragQueryReturnsHitAndMissWarning() {
        var document = service.importDocument(new KnowledgeDocumentImportRequest("处方审核知识",
                AiScenario.PRESCRIPTION_REVIEW, "MANUAL", "kb:rag", "v1", List.of("过敏史"),
                "处方审核必须核对过敏史和相互作用。"));
        service.executeEmbeddingJob(service.createEmbeddingJob(document.id()).jobNo());

        var hit = service.query(AiScenario.PRESCRIPTION_REVIEW, "过敏史", 2);
        var miss = service.query(AiScenario.PRESCRIPTION_REVIEW, "不存在关键词", 2);

        assertThat(hit.hit()).isTrue();
        assertThat(hit.hits()).hasSize(1);
        assertThat(miss.hit()).isFalse();
        assertThat(miss.warnings()).contains("RAG_MISSED");
    }

    @Test
    void activeVectorIndexCanSwitch() {
        var first = importAndIndex("kb:first", "咳嗽三天建议呼吸内科评估。");
        var firstIndex = vectorIndexRepository.findFirstByActiveTrueAndEnabledTrueOrderByIdDesc()
                .orElseThrow().getIndexVersion();
        var second = service.importDocument(new KnowledgeDocumentImportRequest("发热分诊知识",
                AiScenario.TRIAGE, "MANUAL", "kb:second", "v1", List.of("发热"),
                "持续高热需要提高紧急程度。"));
        var secondJob = service.executeEmbeddingJob(service.createEmbeddingJob(second.id()).jobNo());

        assertThat(service.query(AiScenario.TRIAGE, "发热", 3).hit()).isFalse();

        service.activateIndex(secondJob.indexVersion());

        assertThat(vectorIndexRepository.findFirstByActiveTrueAndEnabledTrueOrderByIdDesc()
                .orElseThrow().getIndexVersion()).isEqualTo(secondJob.indexVersion());
        assertThat(service.query(AiScenario.TRIAGE, "发热", 3).hit()).isTrue();
        assertThat(service.query(AiScenario.TRIAGE, "咳嗽", 3).hit()).isFalse();
        assertThat(documentRepository.findById(first.id())).isPresent();
        assertThat(firstIndex).isNotEqualTo(secondJob.indexVersion());
    }

    private com.neusoft.cloudclinic.ai.dto.KnowledgeDocumentResponse importAndIndex(String sourceKey, String content) {
        var document = service.importDocument(new KnowledgeDocumentImportRequest("分诊知识",
                AiScenario.TRIAGE, "MANUAL", sourceKey, "v1", List.of("咳嗽", "呼吸内科"), content));
        var job = service.createEmbeddingJob(document.id());
        var completed = service.executeEmbeddingJob(job.jobNo());
        service.activateIndex(completed.indexVersion());
        return document;
    }
}
