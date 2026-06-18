package com.neusoft.cloudclinic.ai.controller;

import com.neusoft.cloudclinic.ai.application.AiApplicationService;
import com.neusoft.cloudclinic.ai.dto.AiSceneRequest;
import com.neusoft.cloudclinic.ai.dto.AiSceneResponse;
import com.neusoft.cloudclinic.ai.dto.AiStreamChunkRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamCreateRequest;
import com.neusoft.cloudclinic.ai.dto.AiStreamSessionResponse;
import com.neusoft.cloudclinic.ai.dto.PromptTemplateResponse;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiApplicationService aiApplicationService;

    public AiController(AiApplicationService aiApplicationService) {
        this.aiApplicationService = aiApplicationService;
    }

    @PostMapping("/scenes/invoke")
    public Result<AiSceneResponse> invoke(@RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody AiSceneRequest request) {
        return Result.success(aiApplicationService.invoke(request, idempotencyKey));
    }

    @GetMapping("/records/{recordId}")
    public Result<AiSceneResponse> record(@PathVariable Long recordId) {
        return Result.success(aiApplicationService.record(recordId));
    }

    @GetMapping("/prompt-templates")
    public Result<List<PromptTemplateResponse>> promptTemplates() {
        return Result.success(aiApplicationService.promptTemplates());
    }

    @PostMapping("/stream-sessions")
    public Result<AiStreamSessionResponse> createStreamSession(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody AiStreamCreateRequest request) {
        return Result.success(aiApplicationService.createStreamSession(request, idempotencyKey));
    }

    @PostMapping("/stream-sessions/{sessionNo}/chunks")
    public Result<AiStreamSessionResponse> appendChunk(@PathVariable String sessionNo,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody AiStreamChunkRequest request) {
        return Result.success(aiApplicationService.appendChunk(sessionNo, request, traceId, idempotencyKey));
    }

    @GetMapping("/stream-sessions/{sessionNo}")
    public Result<AiStreamSessionResponse> streamStatus(@PathVariable String sessionNo) {
        return Result.success(aiApplicationService.streamStatus(sessionNo));
    }

    @GetMapping(path = "/stream-sessions/{sessionNo}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events(@PathVariable String sessionNo) throws java.io.IOException {
        AiStreamSessionResponse status = aiApplicationService.streamStatus(sessionNo);
        SseEmitter emitter = new SseEmitter(30_000L);
        for (var chunk : status.chunks()) {
            emitter.send(SseEmitter.event().name(chunk.finalChunk() ? "final" : "chunk").data(chunk.content()));
        }
        if (status.finalResult() != null) {
            emitter.send(SseEmitter.event().name("complete").data(status.finalResult()));
        }
        emitter.complete();
        return emitter;
    }
}
