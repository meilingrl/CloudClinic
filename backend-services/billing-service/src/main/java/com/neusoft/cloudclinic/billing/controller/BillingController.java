package com.neusoft.cloudclinic.billing.controller;

import com.neusoft.cloudclinic.billing.application.BillingApplicationService;
import com.neusoft.cloudclinic.billing.dto.ChargeBillResponse;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PaymentResponse;
import com.neusoft.cloudclinic.common.api.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingApplicationService billingApplicationService;

    public BillingController(BillingApplicationService billingApplicationService) {
        this.billingApplicationService = billingApplicationService;
    }

    @GetMapping("/charge-bills")
    public Result<List<ChargeBillResponse>> list(@RequestParam Long patientId) {
        return Result.success(billingApplicationService.listByPatient(patientId));
    }

    @GetMapping("/charge-bills/{chargeBillId}")
    public Result<ChargeBillResponse> get(@PathVariable Long chargeBillId) {
        return Result.success(billingApplicationService.get(chargeBillId));
    }

    @PostMapping("/charge-bills/{chargeBillId}/pay")
    public Result<PaymentResponse> pay(@PathVariable Long chargeBillId,
            @Valid @RequestBody PayChargeBillRequest request) {
        return Result.success(billingApplicationService.pay(chargeBillId, request));
    }
}
