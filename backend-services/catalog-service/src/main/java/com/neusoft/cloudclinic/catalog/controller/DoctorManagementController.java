package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.StaffApplicationService;
import com.neusoft.cloudclinic.catalog.dto.DoctorDetailResponse;
import com.neusoft.cloudclinic.catalog.dto.DoctorRequest;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/staff/doctors")
public class DoctorManagementController {

    private final StaffApplicationService applicationService;

    public DoctorManagementController(StaffApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public Result<DoctorDetailResponse> createDoctor(@RequestBody @Valid DoctorRequest request,
            @CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        return Result.success(applicationService.createDoctor(request, currentUser, traceId));
    }

    @PutMapping("/{doctorProfileId}")
    public Result<DoctorDetailResponse> updateDoctor(@PathVariable Long doctorProfileId,
            @RequestBody @Valid DoctorRequest request,
            @CurrentUser CurrentUserInfo currentUser,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId) {
        return Result.success(applicationService.updateDoctor(doctorProfileId, request, currentUser, traceId));
    }
}
