package com.neusoft.cloudclinic.medicalrecord.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.medicalrecord.application.MedicalRecordApplicationService;
import com.neusoft.cloudclinic.medicalrecord.dto.AiStreamCompletedEventRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.ApplyAiFinalRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.MedicalRecordDraftResponse;
import com.neusoft.cloudclinic.medicalrecord.dto.UpdateArchiveReadinessRequest;
import com.neusoft.cloudclinic.medicalrecord.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/medical-record")
public class InternalMedicalRecordController {

    private final MedicalRecordApplicationService medicalRecordApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalMedicalRecordController(MedicalRecordApplicationService medicalRecordApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.medicalRecordApplicationService = medicalRecordApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/ai-final")
    public Result<MedicalRecordDraftResponse> applyAiFinal(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody ApplyAiFinalRequest request) {
        serviceTokenGuard.requireScope(authorization, "medical-record.draft.ai-final.write", traceId);
        return Result.success(medicalRecordApplicationService.applyAiFinal(request));
    }

    @PostMapping("/ai-stream-completed")
    public Result<MedicalRecordDraftResponse> applyAiStreamCompleted(
            @RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody AiStreamCompletedEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "medical-record.draft.ai-final.write", traceId);
        return Result.success(medicalRecordApplicationService.applyAiStreamCompleted(request));
    }

    @PostMapping("/archive-readiness")
    public Result<Void> updateArchiveReadiness(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody UpdateArchiveReadinessRequest request) {
        serviceTokenGuard.requireScope(authorization, "medical-record.archive-readiness.write", traceId);
        medicalRecordApplicationService.updateArchiveReadiness(request);
        return Result.success(null);
    }
}
