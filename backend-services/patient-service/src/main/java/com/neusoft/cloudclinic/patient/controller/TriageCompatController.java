package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PreConsultationApplicationService;
import com.neusoft.cloudclinic.patient.dto.TriageConsultRequest;
import com.neusoft.cloudclinic.patient.dto.TriageResultResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/triage")
public class TriageCompatController {

    private final PreConsultationApplicationService preConsultationApplicationService;

    public TriageCompatController(PreConsultationApplicationService preConsultationApplicationService) {
        this.preConsultationApplicationService = preConsultationApplicationService;
    }

    @PostMapping("/consult")
    public Result<TriageResultResponse> consult(@CurrentUser CurrentUserInfo currentUser,
            @Valid @RequestBody TriageConsultRequest request) {
        return Result.success(preConsultationApplicationService.compatConsult(currentUser, request));
    }
}
