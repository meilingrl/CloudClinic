package com.neusoft.cloudclinic.ai.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.ai.domain.AiCallMode;
import com.neusoft.cloudclinic.ai.domain.AiCallStatus;
import com.neusoft.cloudclinic.ai.domain.AiInteractionRecord;
import com.neusoft.cloudclinic.ai.domain.AiScenario;
import com.neusoft.cloudclinic.ai.domain.AiStreamFragment;
import com.neusoft.cloudclinic.ai.domain.AiStreamSession;
import com.neusoft.cloudclinic.ai.domain.AiStreamStatus;
import com.neusoft.cloudclinic.ai.domain.PromptTemplateDefinition;
import com.neusoft.cloudclinic.ai.dto.AiSceneRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamChunkRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamCreateRequest;
import com.neusoft.cloudclinic.ai.repository.AiInteractionRecordRepository;
import com.neusoft.cloudclinic.ai.repository.AiStreamFragmentRepository;
import com.neusoft.cloudclinic.ai.repository.AiStreamSessionRepository;
import com.neusoft.cloudclinic.ai.repository.PromptTemplateDefinitionRepository;
import com.neusoft.cloudclinic.ai.dto.RagQueryResponse;
import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class AiApplicationServiceTest {

    private final AiInteractionRecordRepository recordRepository = mock(AiInteractionRecordRepository.class);
    private final PromptTemplateDefinitionRepository templateRepository = mock(PromptTemplateDefinitionRepository.class);
    private final AiStreamSessionRepository streamSessionRepository = mock(AiStreamSessionRepository.class);
    private final AiStreamFragmentRepository streamFragmentRepository = mock(AiStreamFragmentRepository.class);
    private final KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);
    private final AiOutboxEventPublisher outboxEventPublisher = mock(AiOutboxEventPublisher.class);
    private final IdempotencyService idempotencyService = mock(IdempotencyService.class);
    private final Map<Long, AiInteractionRecord> records = new HashMap<>();
    private final Map<String, AiStreamSession> sessions = new HashMap<>();
    private final Map<Long, List<AiStreamFragment>> fragments = new HashMap<>();
    private final AiApplicationService service = new AiApplicationService(recordRepository, templateRepository,
            streamSessionRepository, streamFragmentRepository, knowledgeApplicationService, outboxEventPublisher,
            idempotencyService, new ObjectMapper());

    @Test
    void allRequiredScenesCreateRecordAndReturnStableMockContract() {
        stubRepositories();
        for (AiScenario scenario : EnumSet.allOf(AiScenario.class)) {
            var response = service.invoke(new AiSceneRequest(scenario, "VISIT", "9001",
                    1001L, 301L, Map.of("chiefComplaint", "咳嗽"), false), "ai-invoke-" + scenario.name());

            assertThat(response.aiRecordId()).isNotNull();
            assertThat(response.scenario()).isEqualTo(scenario);
            assertThat(response.status()).isEqualTo(AiCallStatus.SUCCEEDED);
            assertThat(response.mode()).isEqualTo(AiCallMode.MOCK);
            assertThat(response.promptVersion()).endsWith("-v1");
            assertThat(response.result()).isNotEmpty();
        }
    }

    @Test
    void ragMissAddsWarningAndMetadataWithoutBlockingMockResult() {
        stubRepositories();

        var response = service.invoke(new AiSceneRequest(AiScenario.TRIAGE, "PRE_CONSULTATION",
                "pc-1", 1001L, null, Map.of(), false), "ai-invoke-rag-miss");

        assertThat(response.ragHit()).isFalse();
        assertThat(response.warnings()).contains("RAG_MISSED");
        assertThat(response.metadata()).containsKey("rag");
        assertThat(response.result()).containsKey("recommendedDepartmentName");
    }

    @Test
    void degradedScenarioRecordsDegradedModeButKeepsStructuredResult() {
        stubRepositories();

        var response = service.invoke(new AiSceneRequest(AiScenario.PRESCRIPTION_REVIEW, "PRESCRIPTION",
                "rx-1", 1001L, 301L, Map.of(), true), "ai-invoke-degraded");

        assertThat(response.status()).isEqualTo(AiCallStatus.DEGRADED);
        assertThat(response.mode()).isEqualTo(AiCallMode.DEGRADED);
        assertThat(response.warnings()).contains("AI_DEGRADED_MOCK_FALLBACK");
        assertThat(response.result()).containsEntry("reviewStatus", "READY_FOR_CONFIRM");
    }

    @Test
    void promptTemplateMissingFailsFast() {
        when(templateRepository.findFirstByScenarioAndActiveTrueOrderByIdDesc(AiScenario.TRIAGE))
                .thenReturn(Optional.empty());

        stubIdempotency();

        assertThatThrownBy(() -> service.invoke(new AiSceneRequest(AiScenario.TRIAGE, null,
                null, null, null, Map.of(), false), "ai-invoke-missing-template"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void streamSessionAppendsChunksAndWritesFinalBackToRecord() {
        stubRepositories();
        var created = service.createStreamSession(new AiStreamCreateRequest(AiScenario.MEDICAL_RECORD_DRAFT,
                "VISIT", "9001", 1001L, 301L, Map.of("source", "visit snapshot")), "ai-stream-create-1");

        assertThat(created.status()).isEqualTo(AiStreamStatus.OPEN);

        var afterFirst = service.appendChunk(created.streamSessionNo(), new AiStreamChunkRequest("主诉：咳嗽。", false),
                "ai-stream-chunk-1");
        assertThat(afterFirst.chunks()).hasSize(1);

        var completed = service.appendChunk(created.streamSessionNo(), new AiStreamChunkRequest("诊断待确认。", true),
                "trace-ai-stream-1", "ai-stream-chunk-2");

        assertThat(completed.status()).isEqualTo(AiStreamStatus.COMPLETED);
        assertThat(completed.finalResult()).isEqualTo("主诉：咳嗽。诊断待确认。");
        assertThat(records.get(completed.aiRecordId()).getStatus()).isEqualTo(AiCallStatus.COMPLETED);
        verify(outboxEventPublisher).publish(eq("AiStreamCompletedEvent"), eq("AiStreamSession"),
                eq(completed.streamSessionId()), eq(0L), eq("ai.stream.completed.v1"), eq("VISIT"),
                eq("9001"), eq("301"), eq("trace-ai-stream-1"),
                eq("ai-stream-completed:" + completed.streamSessionNo()), anyMap());
    }

    private void stubRepositories() {
        stubIdempotency();
        for (AiScenario scenario : AiScenario.values()) {
            when(templateRepository.findFirstByScenarioAndActiveTrueOrderByIdDesc(scenario))
                    .thenReturn(Optional.of(template(scenario)));
        }
        when(recordRepository.save(any(AiInteractionRecord.class))).thenAnswer(invocation -> {
            AiInteractionRecord record = invocation.getArgument(0);
            if (record.getId() == null) {
                ReflectionTestUtils.setField(record, "id", (long) records.size() + 1);
                ReflectionTestUtils.setField(record, "version", 0L);
            }
            records.put(record.getId(), record);
            return record;
        });
        when(recordRepository.findById(any(Long.class))).thenAnswer(invocation -> Optional.ofNullable(records.get(invocation.getArgument(0))));
        when(knowledgeApplicationService.query(any(AiScenario.class), any(String.class), any(Integer.class)))
                .thenReturn(new RagQueryResponse(AiScenario.TRIAGE, "咳嗽", false, List.of("RAG_MISSED"),
                        List.of(), Map.of("provider", "mock-vector-index")));
        when(streamSessionRepository.save(any(AiStreamSession.class))).thenAnswer(invocation -> {
            AiStreamSession session = invocation.getArgument(0);
            if (session.getId() == null) {
                ReflectionTestUtils.setField(session, "id", (long) sessions.size() + 1);
                ReflectionTestUtils.setField(session, "version", 0L);
            }
            sessions.put(session.getSessionNo(), session);
            return session;
        });
        when(streamSessionRepository.findBySessionNo(any(String.class)))
                .thenAnswer(invocation -> Optional.ofNullable(sessions.get(invocation.getArgument(0))));
        when(streamFragmentRepository.save(any(AiStreamFragment.class))).thenAnswer(invocation -> {
            AiStreamFragment fragment = invocation.getArgument(0);
            ReflectionTestUtils.setField(fragment, "id", (long) fragments.values().stream().mapToInt(List::size).sum() + 1);
            ReflectionTestUtils.setField(fragment, "version", 0L);
            fragments.computeIfAbsent(fragment.getStreamSessionId(), ignored -> new ArrayList<>()).add(fragment);
            return fragment;
        });
        when(streamFragmentRepository.findByStreamSessionIdOrderBySequenceNoAsc(any(Long.class)))
                .thenAnswer(invocation -> List.copyOf(fragments.getOrDefault(invocation.getArgument(0), List.of())));
    }

    @SuppressWarnings("unchecked")
    private void stubIdempotency() {
        when(idempotencyService.execute(any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> ((Supplier<Object>) invocation.getArgument(5)).get());
    }

    private PromptTemplateDefinition template(AiScenario scenario) {
        PromptTemplateDefinition template = new PromptTemplateDefinition();
        ReflectionTestUtils.setField(template, "id", (long) scenario.ordinal() + 1);
        template.setScenario(scenario);
        template.setTemplateVersion(scenario.name().toLowerCase().replace('_', '-') + "-v1");
        template.setTitle(scenario.name());
        template.setActive(true);
        template.setTemplateBody("mock prompt");
        return template;
    }
}
