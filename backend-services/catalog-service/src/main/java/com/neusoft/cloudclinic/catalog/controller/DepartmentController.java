package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.DepartmentApplicationService;
import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.dto.DepartmentRequest;
import com.neusoft.cloudclinic.catalog.dto.DepartmentResponse;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog/departments")
public class DepartmentController {

    private final DepartmentApplicationService applicationService;

    public DepartmentController(DepartmentApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public Result<List<DepartmentResponse>> list(@RequestParam(required = false) CatalogStatus status) {
        return Result.success(applicationService.listDepartments(status));
    }

    @PostMapping
    public Result<DepartmentResponse> create(@RequestBody @Valid DepartmentRequest request,
            @CurrentUser CurrentUserInfo currentUser) {
        return Result.success(applicationService.createDepartment(request, currentUser));
    }

    @PutMapping("/{id}")
    public Result<DepartmentResponse> update(@PathVariable Long id,
            @RequestBody @Valid DepartmentRequest request,
            @CurrentUser CurrentUserInfo currentUser) {
        return Result.success(applicationService.updateDepartment(id, request, currentUser));
    }
}
