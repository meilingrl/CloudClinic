package com.neusoft.cloudclinic.medicalrecord.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.domain.InboxStatus;
import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.medicalrecord.MedicalRecordServiceApplication;
import com.neusoft.cloudclinic.medicalrecord.dto.AiStreamCompletedEventRequest;
import com.neusoft.cloudclinic.medicalrecord.repository.MedicalRecordDraftRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootTest(classes = MedicalRecordServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:medicalrecord-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class MedicalRecordServiceApplicationTest {

    @Autowired
    private MedicalRecordOutboxEventPublisher outboxEventPublisher;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private InboxEventRepository inboxEventRepository;

    @Autowired
    private MedicalRecordDraftRepository draftRepository;

    @Autowired
    private MedicalRecordApplicationService medicalRecordApplicationService;

    @Test
    void contextLoadsWithMedicalRecordAndCommonJpaRepositories() {
        EnableJpaRepositories repositories = MedicalRecordServiceApplication.class
                .getAnnotation(EnableJpaRepositories.class);

        assertThat(outboxEventPublisher).isNotNull();
        assertThat(outboxEventRepository).isNotNull();
        assertThat(repositories.value())
                .contains("com.neusoft.cloudclinic.medicalrecord.repository",
                        "com.neusoft.cloudclinic.common.repository");
    }

    @Test
    void aiStreamCompletedEventWritesDraftAndInboxWithRealJpaRepositories() {
        inboxEventRepository.deleteAll();
        draftRepository.deleteAll();

        var response = medicalRecordApplicationService.applyAiStreamCompleted(new AiStreamCompletedEventRequest(
                "evt-medical-record-ai-1", "AiStreamCompletedEvent", "ai-service", "trace-1",
                "VISIT", "80001", 0, "ai-stream-completed:AIS0001", "MEDICAL_RECORD_DRAFT",
                1L, "AIR0001", 2L, "AIS0001", 1001L, 301L,
                "主诉：咳嗽三天。诊断：上呼吸道感染。",
                Map.of("chiefComplaint", "咳嗽三天", "presentIllness", "咳嗽伴低热",
                        "diagnosis", "上呼吸道感染"),
                true, false, Map.of("provider", "ai-service-test-provider")));

        assertThat(response.id()).isNotNull();
        assertThat(response.status().name()).isEqualTo("READY");
        assertThat(response.aiRecordId()).isEqualTo("AIR0001");
        assertThat(response.aiStreamSessionId()).isEqualTo("AIS0001");
        assertThat(response.diagnosis()).isEqualTo("上呼吸道感染");
        assertThat(inboxEventRepository.findByEventId("evt-medical-record-ai-1"))
                .isPresent()
                .get()
                .satisfies(inbox -> {
                    assertThat(inbox.getHandlerName()).isEqualTo("medical-record.ai-stream-completed");
                    assertThat(inbox.getStatus()).isEqualTo(InboxStatus.PROCESSED);
                    assertThat(inbox.getProcessedAt()).isNotNull();
                });

        var duplicate = medicalRecordApplicationService.applyAiStreamCompleted(new AiStreamCompletedEventRequest(
                "evt-medical-record-ai-1", "AiStreamCompletedEvent", "ai-service", "trace-1",
                "VISIT", "80001", 0, "ai-stream-completed:AIS0001", "MEDICAL_RECORD_DRAFT",
                1L, "AIR0001", 2L, "AIS0001", 1001L, 301L,
                "重复事件不应重写", Map.of("diagnosis", "不应覆盖"), true, false, Map.of()));

        assertThat(duplicate.id()).isEqualTo(response.id());
        assertThat(draftRepository.findById(response.id()).orElseThrow().getDiagnosis()).isEqualTo("上呼吸道感染");
        assertThat(inboxEventRepository.findAll()).hasSize(1);
    }
}
