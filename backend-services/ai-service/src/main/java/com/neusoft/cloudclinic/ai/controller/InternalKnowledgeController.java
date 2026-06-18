package com.neusoft.cloudclinic.ai.controller;

import com.neusoft.cloudclinic.ai.application.KnowledgeApplicationService;
import com.neusoft.cloudclinic.ai.domain.AiScenario;
import com.neusoft.cloudclinic.ai.dto.EmbeddingJobResponse;
import com.neusoft.cloudclinic.ai.dto.KnowledgeChunkResponse;
import com.neusoft.cloudclinic.ai.dto.KnowledgeDocumentImportRequest;
import com.neusoft.cloudclinic.ai.dto.KnowledgeDocumentResponse;
import com.neusoft.cloudclinic.ai.dto.RagQueryRequest;
import com.neusoft.cloudclinic.ai.dto.RagQueryResponse;
import com.neusoft.cloudclinic.ai.dto.VectorIndexMetadataResponse;
import com.neusoft.cloudclinic.ai.security.ServiceTokenGuard;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/ai/knowledge")
public class InternalKnowledgeController {

    private final KnowledgeApplicationService knowledgeApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalKnowledgeController(KnowledgeApplicationService knowledgeApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.knowledgeApplicationService = knowledgeApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/documents")
    public Result<KnowledgeDocumentResponse> importDocument(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody KnowledgeDocumentImportRequest request) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.manage", traceId);
        return Result.success(knowledgeApplicationService.importDocument(request));
    }

    @GetMapping("/documents")
    public Result<List<KnowledgeDocumentResponse>> documents(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestParam(required = false) AiScenario scenario, @RequestParam(required = false) String sourceKey) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.read", traceId);
        return Result.success(knowledgeApplicationService.documents(scenario, sourceKey));
    }

    @GetMapping("/documents/{documentId}/chunks")
    public Result<List<KnowledgeChunkResponse>> chunks(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @PathVariable Long documentId) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.read", traceId);
        return Result.success(knowledgeApplicationService.chunks(documentId));
    }

    @PostMapping("/documents/{documentId}/embedding-jobs")
    public Result<EmbeddingJobResponse> createEmbeddingJob(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @PathVariable Long documentId) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.manage", traceId);
        return Result.success(knowledgeApplicationService.createEmbeddingJob(documentId));
    }

    @PostMapping("/embedding-jobs/{jobNo}/execute")
    public Result<EmbeddingJobResponse> executeEmbeddingJob(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @PathVariable String jobNo) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.manage", traceId);
        return Result.success(knowledgeApplicationService.executeEmbeddingJob(jobNo));
    }

    @PutMapping("/vector-indexes/{indexVersion}/enabled")
    public Result<VectorIndexMetadataResponse> setIndexEnabled(
            @RequestHeader("Authorization") String authorization, @PathVariable String indexVersion,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestParam boolean enabled) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.manage", traceId);
        return Result.success(knowledgeApplicationService.setIndexEnabled(indexVersion, enabled));
    }

    @PostMapping("/vector-indexes/{indexVersion}/activate")
    public Result<VectorIndexMetadataResponse> activateIndex(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @PathVariable String indexVersion) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.manage", traceId);
        return Result.success(knowledgeApplicationService.activateIndex(indexVersion));
    }

    @PostMapping("/rag/query")
    public Result<RagQueryResponse> query(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody RagQueryRequest request) {
        serviceTokenGuard.requireScope(authorization, "ai.knowledge.read", traceId);
        return Result.success(knowledgeApplicationService.query(request));
    }
}
