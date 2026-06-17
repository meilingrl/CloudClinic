package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PatientApplicationService;
import com.neusoft.cloudclinic.patient.dto.PatientProfileResponse;
import com.neusoft.cloudclinic.patient.dto.PatientProfileUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient/profile")
public class PatientProfileController {

    private final PatientApplicationService patientApplicationService;

    public PatientProfileController(PatientApplicationService patientApplicationService) {
        this.patientApplicationService = patientApplicationService;
    }

    @GetMapping
    public Result<PatientProfileResponse> getProfile(@CurrentUser CurrentUserInfo currentUser) {
        return Result.success(patientApplicationService.getProfile(currentUser));
    }

    @PutMapping
    public Result<PatientProfileResponse> updateProfile(@CurrentUser CurrentUserInfo currentUser,
            @Valid @RequestBody PatientProfileUpdateRequest request) {
        return Result.success(patientApplicationService.updateProfile(currentUser, request));
    }
}
