package com.neusoft.cloudclinic.billing.controller;

import com.neusoft.cloudclinic.billing.application.BillingApplicationService;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillResult;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PaymentResponse;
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
            @PathVariable Long chargeBillId, @Valid @RequestBody PayChargeBillRequest request) {
        serviceTokenGuard.requireScope(authorization, "billing.payment.create");
        return Result.success(billingApplicationService.pay(chargeBillId, request));
    }
}
