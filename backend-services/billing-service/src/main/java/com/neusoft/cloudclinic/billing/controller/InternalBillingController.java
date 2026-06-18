package com.neusoft.cloudclinic.billing.controller;

import com.neusoft.cloudclinic.billing.application.BillingApplicationService;
import com.neusoft.cloudclinic.billing.dto.ApplyRefundRequest;
import com.neusoft.cloudclinic.billing.dto.ApproveRefundRequest;
import com.neusoft.cloudclinic.billing.dto.CancelChargeBillResult;
import com.neusoft.cloudclinic.billing.dto.CloseRefundRequest;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillResult;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PaymentResponse;
import com.neusoft.cloudclinic.billing.dto.RefundResponse;
import com.neusoft.cloudclinic.billing.dto.RejectRefundRequest;
import com.neusoft.cloudclinic.billing.security.ServiceTokenGuard;
import com.neusoft.cloudclinic.common.api.Result;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/billing")
public class InternalBillingController {

    private final BillingApplicationService billingApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalBillingController(BillingApplicationService billingApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.billingApplicationService = billingApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/charge-bills")
    public Result<CreateChargeBillResult> createChargeBill(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @Valid @RequestBody CreateChargeBillRequest request) {
        Claims claims = serviceTokenGuard.requireScope(authorization, "billing.charge.create");
        return Result.success(billingApplicationService.createChargeBill(request, claims.getSubject()));
    }

    @PostMapping("/charge-bills/{chargeBillId}/pay")
    public Result<PaymentResponse> pay(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long chargeBillId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody PayChargeBillRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.payment.create");
        return Result.success(billingApplicationService.pay(chargeBillId, request, idempotencyKey));
    }

    @PostMapping("/charge-bills/{chargeBillId}/cancel-unpaid")
    public Result<CancelChargeBillResult> cancelUnpaidChargeBill(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long chargeBillId,
            @RequestBody(required = false) String reason) {
        serviceTokenGuard.requireScope(authorization, "billing.charge.cancel");
        return Result.success(billingApplicationService.cancelUnpaidChargeBill(chargeBillId, reason));
    }

    @PostMapping("/charge-bills/{chargeBillId}/refunds")
    public Result<RefundResponse> applyRefund(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long chargeBillId, @Valid @RequestBody ApplyRefundRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.refund.apply");
        return Result.success(billingApplicationService.applyRefund(chargeBillId, request));
    }

    @PostMapping("/refunds/{refundId}/approve")
    public Result<RefundResponse> approveRefund(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long refundId, @Valid @RequestBody(required = false) ApproveRefundRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.refund.approve");
        return Result.success(billingApplicationService.approveRefund(refundId, request));
    }

    @PostMapping("/refunds/{refundId}/reject")
    public Result<RefundResponse> rejectRefund(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long refundId, @Valid @RequestBody RejectRefundRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.refund.reject");
        return Result.success(billingApplicationService.rejectRefund(refundId, request));
    }

    @PostMapping("/refunds/{refundId}/manual-close")
    public Result<RefundResponse> closeRefund(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @PathVariable Long refundId, @Valid @RequestBody CloseRefundRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.refund.manual-close");
        return Result.success(billingApplicationService.closeFailedRefund(refundId, request));
    }
}
