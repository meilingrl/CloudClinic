package com.neusoft.cloudclinic.medicaltech.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.medicaltech.application.MedicalTechApplicationService;
import com.neusoft.cloudclinic.medicaltech.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.medicaltech.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.medicaltech.dto.MedicalTechTaskResponse;
import com.neusoft.cloudclinic.medicaltech.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/medical-tech")
public class InternalMedicalTechController {

    private final MedicalTechApplicationService medicalTechApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalMedicalTechController(MedicalTechApplicationService medicalTechApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.medicalTechApplicationService = medicalTechApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/payment-succeeded-events")
    public Result<MedicalTechTaskResponse> applyPaymentSucceeded(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody ApplyPaymentSucceededEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "medical-tech.task.apply-payment-succeeded", traceId);
        return Result.success(medicalTechApplicationService.applyPaymentSucceeded(request));
    }

    @PostMapping("/refund-terminal-events")
    public Result<MedicalTechTaskResponse> applyRefundTerminal(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody ApplyRefundTerminalEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "medical-tech.refund.apply-terminal", traceId);
        return Result.success(medicalTechApplicationService.applyRefundTerminal(request));
    }
}
