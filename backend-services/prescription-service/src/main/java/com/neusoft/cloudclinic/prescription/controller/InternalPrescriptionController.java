package com.neusoft.cloudclinic.prescription.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.prescription.application.PrescriptionApplicationService;
import com.neusoft.cloudclinic.prescription.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.prescription.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.prescription.dto.PrescriptionResponse;
import com.neusoft.cloudclinic.prescription.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/prescription")
public class InternalPrescriptionController {

    private final PrescriptionApplicationService prescriptionApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalPrescriptionController(PrescriptionApplicationService prescriptionApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.prescriptionApplicationService = prescriptionApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/payment-succeeded-events")
    public Result<PrescriptionResponse> applyPaymentSucceeded(@RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ApplyPaymentSucceededEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "prescription.payment.apply-succeeded");
        return Result.success(prescriptionApplicationService.applyPaymentSucceeded(request));
    }

    @PostMapping("/refund-terminal-events")
    public Result<PrescriptionResponse> applyRefundTerminal(@RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ApplyRefundTerminalEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "prescription.refund.apply-terminal");
        return Result.success(prescriptionApplicationService.applyRefundTerminal(request));
    }

    @PostMapping("/compensations/{prescriptionId}/retry-withdraw")
    public Result<PrescriptionResponse> retryWithdrawCompensation(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long prescriptionId) {
        serviceTokenGuard.requireScope(authorization, "prescription.compensation.retry");
        return Result.success(prescriptionApplicationService.retryWithdrawCompensation(prescriptionId));
    }
}
