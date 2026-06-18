package com.neusoft.cloudclinic.registration.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.registration.application.RegistrationApplicationService;
import com.neusoft.cloudclinic.registration.dto.RegistrationResponse;
import com.neusoft.cloudclinic.registration.security.ServiceTokenGuard;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/registration/compensations")
public class InternalCompensationController {

    private final RegistrationApplicationService registrationApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalCompensationController(RegistrationApplicationService registrationApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.registrationApplicationService = registrationApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/{registrationId}/retry")
    public Result<RegistrationResponse> retry(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @PathVariable Long registrationId) {
        serviceTokenGuard.requireScope(authorization, "registration.compensation.retry", traceId);
        return Result.success(registrationApplicationService.retryCompensation(registrationId));
    }
}
