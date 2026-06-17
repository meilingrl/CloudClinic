package com.neusoft.cloudclinic.outpatient.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.outpatient.application.OutpatientApplicationService;
import com.neusoft.cloudclinic.outpatient.dto.ApplyRegistrationPaidEventRequest;
import com.neusoft.cloudclinic.outpatient.dto.VisitCaseResponse;
import com.neusoft.cloudclinic.outpatient.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/outpatient")
public class InternalOutpatientController {

    private final OutpatientApplicationService outpatientApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalOutpatientController(OutpatientApplicationService outpatientApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.outpatientApplicationService = outpatientApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/registration-paid-events")
    public Result<VisitCaseResponse> applyRegistrationPaid(@RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ApplyRegistrationPaidEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "outpatient.visit.apply-registration-paid");
        return Result.success(outpatientApplicationService.applyRegistrationPaid(request));
    }
}
