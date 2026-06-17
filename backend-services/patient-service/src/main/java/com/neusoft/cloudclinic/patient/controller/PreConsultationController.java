package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PreConsultationApplicationService;
import com.neusoft.cloudclinic.patient.dto.AppendPreConsultationMessageRequest;
import com.neusoft.cloudclinic.patient.dto.CreatePreConsultationSessionRequest;
import com.neusoft.cloudclinic.patient.dto.PreConsultationSessionResponse;
import com.neusoft.cloudclinic.patient.dto.TriageResultResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient/pre-consultations")
public class PreConsultationController {

    private final PreConsultationApplicationService preConsultationApplicationService;

    public PreConsultationController(PreConsultationApplicationService preConsultationApplicationService) {
        this.preConsultationApplicationService = preConsultationApplicationService;
    }

    @PostMapping
    public Result<PreConsultationSessionResponse> create(@CurrentUser CurrentUserInfo currentUser,
            @Valid @RequestBody CreatePreConsultationSessionRequest request) {
        return Result.success(preConsultationApplicationService.createSession(currentUser, request));
    }

    @PostMapping("/{sessionId}/messages")
    public Result<PreConsultationSessionResponse> appendMessage(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long sessionId, @Valid @RequestBody AppendPreConsultationMessageRequest request) {
        return Result.success(preConsultationApplicationService.appendMessage(currentUser, sessionId, request));
    }

    @GetMapping("/{sessionId}")
    public Result<PreConsultationSessionResponse> get(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long sessionId) {
        return Result.success(preConsultationApplicationService.getSession(currentUser, sessionId));
    }

    @PostMapping("/{sessionId}/triage")
    public Result<TriageResultResponse> triage(@CurrentUser CurrentUserInfo currentUser,
            @PathVariable Long sessionId) {
        return Result.success(preConsultationApplicationService.triage(currentUser, sessionId));
    }
}
