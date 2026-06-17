package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PatientApplicationService;
import com.neusoft.cloudclinic.patient.application.PatientLoginApplicationService;
import com.neusoft.cloudclinic.patient.dto.PatientInfoResponse;
import com.neusoft.cloudclinic.patient.dto.PatientLoginRequest;
import com.neusoft.cloudclinic.patient.dto.PatientLoginResponse;
import com.neusoft.cloudclinic.patient.dto.PatientRegisterRequest;
import com.neusoft.cloudclinic.patient.dto.PatientRegisterResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient")
public class PatientCompatController {

    private final PatientApplicationService patientApplicationService;
    private final PatientLoginApplicationService patientLoginApplicationService;

    public PatientCompatController(PatientApplicationService patientApplicationService,
            PatientLoginApplicationService patientLoginApplicationService) {
        this.patientApplicationService = patientApplicationService;
        this.patientLoginApplicationService = patientLoginApplicationService;
    }

    @PostMapping("/register")
    public Result<PatientRegisterResponse> register(@Valid @RequestBody PatientRegisterRequest request) {
        return Result.success(patientApplicationService.register(request));
    }

    @PostMapping("/login")
    public Result<PatientLoginResponse> login(@Valid @RequestBody PatientLoginRequest request) {
        return Result.success(patientLoginApplicationService.login(request));
    }

    @GetMapping("/info")
    public Result<PatientInfoResponse> info(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(patientApplicationService.getInfo(currentUser));
    }
}
