package com.neusoft.cloudclinic.treatment.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.treatment.application.TreatmentApplicationService;
import com.neusoft.cloudclinic.treatment.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.treatment.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.treatment.dto.TreatmentTaskResponse;
import com.neusoft.cloudclinic.treatment.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/treatment")
public class InternalTreatmentController {

    private final TreatmentApplicationService treatmentApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalTreatmentController(TreatmentApplicationService treatmentApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.treatmentApplicationService = treatmentApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/payment-succeeded-events")
    public Result<TreatmentTaskResponse> applyPaymentSucceeded(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody ApplyPaymentSucceededEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "treatment.task.apply-payment-succeeded", traceId);
        return Result.success(treatmentApplicationService.applyPaymentSucceeded(request));
    }

    @PostMapping("/refund-terminal-events")
    public Result<TreatmentTaskResponse> applyRefundTerminal(@RequestHeader("Authorization") String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @Valid @RequestBody ApplyRefundTerminalEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "treatment.refund.apply-terminal", traceId);
        return Result.success(treatmentApplicationService.applyRefundTerminal(request));
    }
}
