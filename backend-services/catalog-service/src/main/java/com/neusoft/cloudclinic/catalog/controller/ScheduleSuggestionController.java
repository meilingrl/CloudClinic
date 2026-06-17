package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.ScheduleSuggestionApplicationService;
import com.neusoft.cloudclinic.catalog.dto.ScheduleSuggestionCreateRequest;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/schedule-suggestions")
public class ScheduleSuggestionController {

    private final ScheduleSuggestionApplicationService applicationService;

    public ScheduleSuggestionController(ScheduleSuggestionApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public Result<Object> create(@RequestBody @Valid ScheduleSuggestionCreateRequest request,
            @CurrentUser CurrentUserInfo currentUser) {
        return Result.success(applicationService.createScheduleSuggestion(request, currentUser));
    }
}
