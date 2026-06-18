package com.neusoft.cloudclinic.registration.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.registration.application.RegistrationApplicationService;
import com.neusoft.cloudclinic.registration.dto.CancelRegistrationRequest;
import com.neusoft.cloudclinic.registration.dto.CreateRegistrationRequest;
import com.neusoft.cloudclinic.registration.dto.RegistrationResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/registration")
public class RegistrationCompatController {

    private final RegistrationApplicationService registrationApplicationService;

    public RegistrationCompatController(RegistrationApplicationService registrationApplicationService) {
        this.registrationApplicationService = registrationApplicationService;
    }

    @PostMapping("/create")
    public Result<RegistrationResponse> create(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateRegistrationRequest request) {
        return Result.success(registrationApplicationService.create(currentUser, request, idempotencyKey));
    }

    @GetMapping("/list")
    public Result<List<RegistrationResponse>> list(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(registrationApplicationService.listMine(currentUser));
    }

    @PostMapping("/cancel")
    public Result<RegistrationResponse> cancel(@CurrentUser CurrentUserInfo currentUser,
            @RequestParam Long registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody(required = false) CancelRegistrationRequest request) {
        return Result.success(registrationApplicationService.cancel(currentUser, registrationId, request,
                idempotencyKey));
    }
}
