package com.neusoft.cloudclinic.pharmacy.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.pharmacy.application.PharmacyApplicationService;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseStatus;
import com.neusoft.cloudclinic.pharmacy.dto.CompleteDispenseRequest;
import com.neusoft.cloudclinic.pharmacy.dto.CompletePharmacyReturnRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseOrderResponse;
import com.neusoft.cloudclinic.pharmacy.dto.PharmacyReturnResponse;
import com.neusoft.cloudclinic.pharmacy.dto.PrepareDispenseRequest;
import com.neusoft.cloudclinic.pharmacy.dto.RequestPharmacyReturnRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pharmacy")
public class PharmacyController {

    private final PharmacyApplicationService pharmacyApplicationService;

    public PharmacyController(PharmacyApplicationService pharmacyApplicationService) {
        this.pharmacyApplicationService = pharmacyApplicationService;
    }

    @GetMapping({"/dispense-orders", "/queue"})
    public Result<List<DispenseOrderResponse>> queue(@RequestParam(required = false) DispenseStatus status) {
        return Result.success(pharmacyApplicationService.queue(status));
    }

    @GetMapping("/dispense-orders/{orderId}")
    public Result<DispenseOrderResponse> getOrder(@PathVariable Long orderId) {
        return Result.success(pharmacyApplicationService.getOrder(orderId));
    }

    @GetMapping("/dispense-orders/mine")
    public Result<List<DispenseOrderResponse>> listMine(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(pharmacyApplicationService.listMine(currentUser));
    }

    @PostMapping("/dispense-orders/{orderId}/prepare")
    public Result<DispenseOrderResponse> prepare(@PathVariable Long orderId,
            @CurrentUser CurrentUserInfo currentUser, @Valid @RequestBody(required = false) PrepareDispenseRequest request) {
        return Result.success(pharmacyApplicationService.prepare(orderId, currentUser, request));
    }

    @PostMapping("/dispense-orders/{orderId}/dispense")
    public Result<DispenseOrderResponse> complete(@PathVariable Long orderId,
            @CurrentUser CurrentUserInfo currentUser, @Valid @RequestBody(required = false) CompleteDispenseRequest request) {
        return Result.success(pharmacyApplicationService.complete(orderId, currentUser, request));
    }

    @PostMapping("/dispense-orders/{orderId}/returns")
    public Result<PharmacyReturnResponse> requestReturn(@PathVariable Long orderId,
            @CurrentUser CurrentUserInfo currentUser, @Valid @RequestBody RequestPharmacyReturnRequest request) {
        return Result.success(pharmacyApplicationService.requestReturn(orderId, currentUser, request));
    }

    @GetMapping("/dispense-orders/{orderId}/returns")
    public Result<List<PharmacyReturnResponse>> listReturns(@PathVariable Long orderId) {
        return Result.success(pharmacyApplicationService.listReturns(orderId));
    }

    @PostMapping("/returns/{returnId}/complete")
    public Result<PharmacyReturnResponse> completeReturn(@PathVariable Long returnId,
            @CurrentUser CurrentUserInfo currentUser,
            @Valid @RequestBody(required = false) CompletePharmacyReturnRequest request) {
        return Result.success(pharmacyApplicationService.completeReturn(returnId, currentUser, request));
    }
}
