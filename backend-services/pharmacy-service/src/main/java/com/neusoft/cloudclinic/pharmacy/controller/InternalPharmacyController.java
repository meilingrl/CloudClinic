package com.neusoft.cloudclinic.pharmacy.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.pharmacy.application.PharmacyApplicationService;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyPrescriptionPaidEventRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseOrderResponse;
import com.neusoft.cloudclinic.pharmacy.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/pharmacy")
public class InternalPharmacyController {

    private final PharmacyApplicationService pharmacyApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalPharmacyController(PharmacyApplicationService pharmacyApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.pharmacyApplicationService = pharmacyApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/prescription-paid-events")
    public Result<DispenseOrderResponse> applyPrescriptionPaid(@RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ApplyPrescriptionPaidEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "pharmacy.prescription-paid.apply");
        return Result.success(pharmacyApplicationService.applyPrescriptionPaid(request));
    }
}
