package com.neusoft.cloudclinic.ai.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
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
import com.neusoft.cloudclinic.ai.dto.AiSceneResponse;
import com.neusoft.cloudclinic.ai.dto.AiStreamChunkRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamChunkResponse;
import com.neusoft.cloudclinic.ai.dto.AiStreamCreateRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamSessionResponse;
import com.neusoft.cloudclinic.ai.dto.PromptTemplateResponse;
import com.neusoft.cloudclinic.ai.repository.AiInteractionRecordRepository;
import com.neusoft.cloudclinic.ai.repository.AiStreamFragmentRepository;
import com.neusoft.cloudclinic.ai.repository.AiStreamSessionRepository;
import com.neusoft.cloudclinic.ai.repository.PromptTemplateDefinitionRepository;
import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiApplicationService {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };

    private final AiInteractionRecordRepository recordRepository;
    private final PromptTemplateDefinitionRepository templateRepository;
    private final AiStreamSessionRepository streamSessionRepository;
    private final AiStreamFragmentRepository streamFragmentRepository;
    private final KnowledgeApplicationService knowledgeApplicationService;
    private final AiOutboxEventPublisher outboxEventPublisher;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public AiApplicationService(AiInteractionRecordRepository recordRepository,
            PromptTemplateDefinitionRepository templateRepository, AiStreamSessionRepository streamSessionRepository,
            AiStreamFragmentRepository streamFragmentRepository, KnowledgeApplicationService knowledgeApplicationService,
            AiOutboxEventPublisher outboxEventPublisher, IdempotencyService idempotencyService,
            ObjectMapper objectMapper) {
        this.recordRepository = recordRepository;
        this.templateRepository = templateRepository;
        this.streamSessionRepository = streamSessionRepository;
        this.streamFragmentRepository = streamFragmentRepository;
        this.knowledgeApplicationService = knowledgeApplicationService;
        this.outboxEventPublisher = outboxEventPublisher;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AiSceneResponse invoke(AiSceneRequest request, String idempotencyKey) {
        return idempotencyService.execute(idempotencyKey, "AI_SCENE_INVOKE", businessKey(request),
                request, AiSceneResponse.class, () -> doInvoke(request));
    }

    private AiSceneResponse doInvoke(AiSceneRequest request) {
        PromptTemplateDefinition template = templateFor(request.scenario());
        boolean degraded = Boolean.TRUE.equals(request.forceDegraded());
        MockResult mock = mockResult(request.scenario(), degraded);
        var rag = knowledgeApplicationService.query(request.scenario(), ragKeyword(request), 3);

        AiInteractionRecord record = new AiInteractionRecord();
        record.setRecordNo(nextNo("AIR"));
        record.setScenario(request.scenario());
        record.setBusinessType(request.businessType());
        record.setBusinessId(request.businessId());
        record.setPatientId(request.patientId());
        record.setOperatorStaffId(request.operatorStaffId());
        record.setPromptVersion(template.getTemplateVersion());
        record.setMode(degraded ? AiCallMode.DEGRADED : AiCallMode.MOCK);
        record.setStatus(degraded ? AiCallStatus.DEGRADED : AiCallStatus.SUCCEEDED);
        record.setInputSnapshot(write(request.input() == null ? Map.of() : request.input()));
        record.setResultJson(write(mock.result()));
        List<String> warnings = new ArrayList<>(mock.warnings());
        warnings.addAll(rag.warnings().stream().filter(warning -> !warnings.contains(warning)).toList());
        Map<String, Object> metadata = new LinkedHashMap<>(mock.metadata());
        metadata.put("rag", rag.metadata());
        metadata.put("ragHits", rag.hits());
        record.setWarningJson(write(warnings));
        record.setMetadataJson(write(metadata));
        record.setRagHit(rag.hit());
        record.setRagSummary(rag.hit()
                ? "RAG_HIT: " + rag.hits().size() + " knowledge chunks matched active mock index"
                : "RAG_MISSED: active mock vector index returned no knowledge chunks");
        record.setCompletedAt(LocalDateTime.now());
        recordRepository.save(record);

        return toSceneResponse(record);
    }

    @Transactional(readOnly = true)
    public AiSceneResponse record(Long recordId) {
        return toSceneResponse(requireRecord(recordId));
    }

    @Transactional(readOnly = true)
    public List<PromptTemplateResponse> promptTemplates() {
        return templateRepository.findAll().stream().map(template -> new PromptTemplateResponse(template.getId(),
                template.getScenario(), template.getTemplateVersion(), template.getTitle(), template.isActive())).toList();
    }

    @Transactional
    public AiStreamSessionResponse createStreamSession(AiStreamCreateRequest request, String idempotencyKey) {
        return idempotencyService.execute(idempotencyKey, "AI_STREAM_CREATE", businessKey(request),
                request, AiStreamSessionResponse.class, () -> doCreateStreamSession(request));
    }

    private AiStreamSessionResponse doCreateStreamSession(AiStreamCreateRequest request) {
        AiSceneResponse scene = doInvoke(new AiSceneRequest(request.scenario(), request.businessType(),
                request.businessId(), request.patientId(), request.operatorStaffId(), request.input(), false));
        AiInteractionRecord record = requireRecord(scene.aiRecordId());
        record.setStatus(AiCallStatus.STREAMING);

        AiStreamSession session = new AiStreamSession();
        session.setSessionNo(nextNo("AIS"));
        session.setAiRecordId(record.getId());
        session.setScenario(request.scenario());
        session.setStatus(AiStreamStatus.OPEN);
        session.setStreamAccessToken(UUID.randomUUID().toString().replace("-", ""));
        streamSessionRepository.save(session);

        return toStreamResponse(session);
    }

    @Transactional
    public AiStreamSessionResponse appendChunk(String sessionNo, AiStreamChunkRequest request, String idempotencyKey) {
        return appendChunk(sessionNo, request, null, idempotencyKey);
    }

    @Transactional
    public AiStreamSessionResponse appendChunk(String sessionNo, AiStreamChunkRequest request, String traceId,
            String idempotencyKey) {
        return idempotencyService.execute(idempotencyKey, "AI_STREAM_APPEND", "stream:" + sessionNo,
                Map.of("sessionNo", sessionNo, "request", request), AiStreamSessionResponse.class,
                () -> doAppendChunk(sessionNo, request, traceId));
    }

    private AiStreamSessionResponse doAppendChunk(String sessionNo, AiStreamChunkRequest request, String traceId) {
        AiStreamSession session = requireSession(sessionNo);
        if (session.getStatus() != AiStreamStatus.OPEN) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "stream session is not open");
        }
        List<AiStreamFragment> existing = streamFragmentRepository.findByStreamSessionIdOrderBySequenceNoAsc(session.getId());
        AiStreamFragment fragment = new AiStreamFragment();
        fragment.setStreamSessionId(session.getId());
        fragment.setSequenceNo(existing.size() + 1);
        fragment.setContent(request.content());
        fragment.setFinalChunk(Boolean.TRUE.equals(request.finalChunk()));
        streamFragmentRepository.save(fragment);

        if (fragment.isFinalChunk()) {
            List<AiStreamFragment> all = new ArrayList<>(existing);
            all.add(fragment);
            String finalText = all.stream().map(AiStreamFragment::getContent).reduce("", String::concat);
            session.setStatus(AiStreamStatus.COMPLETED);
            session.setFinalResult(finalText);
            session.setCompletedAt(LocalDateTime.now());
            AiInteractionRecord record = requireRecord(session.getAiRecordId());
            record.setStatus(AiCallStatus.COMPLETED);
            record.setCompletedAt(LocalDateTime.now());
            Map<String, Object> finalResult = readMap(record.getResultJson());
            finalResult.put("streamFinal", finalText);
            record.setResultJson(write(finalResult));
            publishAiStreamCompleted(record, session, finalText, finalResult, traceId);
        }
        return toStreamResponse(session);
    }

    @Transactional(readOnly = true)
    public AiStreamSessionResponse streamStatus(String sessionNo) {
        return toStreamResponse(requireSession(sessionNo));
    }

    private MockResult mockResult(AiScenario scenario, boolean degraded) {
        Map<String, Object> result = new LinkedHashMap<>();
        switch (scenario) {
            case TRIAGE -> {
                result.put("recommendedDepartmentName", "呼吸内科");
                result.put("urgency", "MEDIUM");
                result.put("summary", "根据主诉建议优先呼吸内科评估，医生确认后再进入挂号。");
            }
            case PRE_CONSULTATION_CHAT -> {
                result.put("nextQuestion", "请补充症状持续时间、体温和既往过敏史。");
                result.put("canProceedToTriage", true);
            }
            case DIAGNOSTIC_ASSIST -> {
                result.put("diagnosticSuggestions", List.of("上呼吸道感染", "急性支气管炎待排"));
                result.put("doctorReviewRequired", true);
            }
            case ORDER_SUGGESTION -> {
                result.put("examSuggestions", List.of("血常规"));
                result.put("treatmentSuggestions", List.of("雾化治疗按需评估"));
            }
            case PRESCRIPTION_REVIEW -> {
                result.put("riskLevel", "LOW");
                result.put("suggestions", List.of("确认过敏史后可由医生决定是否继续开具"));
                result.put("reviewStatus", "READY_FOR_CONFIRM");
            }
            case MEDICAL_RECORD_DRAFT -> {
                result.put("chiefComplaint", "咳嗽三天");
                result.put("presentIllness", "咳嗽伴低热，需医生确认细节。");
                result.put("diagnosis", "上呼吸道感染待确认");
            }
            case EXAMINATION_REPORT_ASSIST -> {
                result.put("reportType", "EXAMINATION");
                result.put("preliminaryFindings", List.of("胸部影像未见明确急性异常征象", "建议结合临床症状复核"));
                result.put("impression", "AI 初步检查报告仅供检查医生复核");
                result.put("doctorReviewRequired", true);
            }
            case LAB_REPORT_ASSIST -> {
                result.put("reportType", "LAB_TEST");
                result.put("abnormalIndicators", List.of("白细胞计数接近参考范围上限"));
                result.put("interpretation", "AI 初步检验报告提示轻度炎症可能，需检验医生结合样本质量复核");
                result.put("doctorReviewRequired", true);
            }
            case IMAGE_ANALYSIS -> {
                result.put("analysisType", "IMAGE");
                result.put("bodyPart", "胸部");
                result.put("findings", List.of("未识别明显占位性病变", "图像质量满足教学演示分析"));
                result.put("overlayHints", List.of("肺野区域", "纵隔区域"));
                result.put("confidence", "MOCK_STABLE");
                result.put("doctorReviewRequired", true);
            }
            default -> throw new BusinessException(ErrorCode.VALIDATION_FAILED, "unsupported ai scenario");
        }

        List<String> warnings = new ArrayList<>();
        if (degraded) {
            warnings.add("AI_DEGRADED_MOCK_FALLBACK");
        }
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("provider", degraded ? "degraded-mock" : "stable-mock");
        metadata.put("springAiBoundary", "ai-service");
        return new MockResult(result, warnings, metadata);
    }

    private PromptTemplateDefinition templateFor(AiScenario scenario) {
        return templateRepository.findFirstByScenarioAndActiveTrueOrderByIdDesc(scenario)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "prompt template not found"));
    }

    private AiSceneResponse toSceneResponse(AiInteractionRecord record) {
        return new AiSceneResponse(record.getId(), record.getRecordNo(), record.getScenario(), record.getStatus(),
                record.getMode(), record.getPromptVersion(), record.isRagHit(), readMap(record.getResultJson()),
                readList(record.getWarningJson()), readMap(record.getMetadataJson()));
    }

    private AiStreamSessionResponse toStreamResponse(AiStreamSession session) {
        List<AiStreamChunkResponse> chunks = streamFragmentRepository.findByStreamSessionIdOrderBySequenceNoAsc(session.getId())
                .stream()
                .map(fragment -> new AiStreamChunkResponse(fragment.getSequenceNo(), fragment.getContent(),
                        fragment.isFinalChunk()))
                .toList();
        AiInteractionRecord record = requireRecord(session.getAiRecordId());
        String sseUrl = "/api/ai/stream-sessions/" + session.getSessionNo()
                + "/events?streamAccessToken=" + session.getStreamAccessToken();
        return new AiStreamSessionResponse(record.getId(), record.getRecordNo(), session.getId(),
                session.getSessionNo(), session.getStatus(), sseUrl, session.getStreamAccessToken(),
                session.getFinalResult(), chunks);
    }

    private void publishAiStreamCompleted(AiInteractionRecord record, AiStreamSession session, String finalText,
            Map<String, Object> finalResult, String traceId) {
        String idempotencyKey = "ai-stream-completed:" + session.getSessionNo();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("aiRecordId", record.getId());
        payload.put("aiRecordNo", record.getRecordNo());
        payload.put("streamSessionId", session.getId());
        payload.put("streamSessionNo", session.getSessionNo());
        payload.put("scene", record.getScenario().name());
        payload.put("scenario", record.getScenario().name());
        payload.put("businessType", record.getBusinessType());
        payload.put("businessId", record.getBusinessId());
        payload.put("patientId", record.getPatientId());
        payload.put("operatorStaffId", record.getOperatorStaffId());
        payload.put("promptVersion", record.getPromptVersion());
        payload.put("mode", record.getMode().name());
        payload.put("status", record.getStatus().name());
        payload.put("finalText", finalText);
        payload.put("finalResult", finalResult);
        payload.put("ragHit", record.isRagHit());
        payload.put("ragSummary", record.getRagSummary());
        payload.put("warnings", readList(record.getWarningJson()));
        payload.put("metadata", readMap(record.getMetadataJson()));
        payload.put("completedAt", session.getCompletedAt().toString());
        payload.put("traceId", traceId);
        payload.put("idempotencyKey", idempotencyKey);
        outboxEventPublisher.publish("AiStreamCompletedEvent", "AiStreamSession", session.getId(),
                session.getVersion(), "ai.stream.completed.v1", record.getBusinessType(), record.getBusinessId(),
                record.getOperatorStaffId() == null ? null : String.valueOf(record.getOperatorStaffId()),
                traceId, idempotencyKey, payload);
    }

    private AiInteractionRecord requireRecord(Long recordId) {
        return recordRepository.findById(recordId).orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    private AiStreamSession requireSession(String sessionNo) {
        return streamSessionRepository.findBySessionNo(sessionNo)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    private String nextNo(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 29);
    }

    private String businessKey(AiSceneRequest request) {
        return request.businessType() + ":" + request.businessId() + ":scenario:" + request.scenario();
    }

    private String businessKey(AiStreamCreateRequest request) {
        return request.businessType() + ":" + request.businessId() + ":stream:" + request.scenario();
    }

    private String ragKeyword(AiSceneRequest request) {
        if (request.input() == null || request.input().isEmpty()) {
            return request.scenario().name();
        }
        Object explicit = request.input().get("keyword");
        if (explicit == null) {
            explicit = request.input().get("chiefComplaint");
        }
        if (explicit == null) {
            explicit = request.input().get("summary");
        }
        return explicit == null ? request.input().toString() : explicit.toString();
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "json serialization failed");
        }
    }

    private Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "json parse failed");
        }
    }

    private List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "json parse failed");
        }
    }

    private record MockResult(Map<String, Object> result, List<String> warnings, Map<String, Object> metadata) {
    }
}
