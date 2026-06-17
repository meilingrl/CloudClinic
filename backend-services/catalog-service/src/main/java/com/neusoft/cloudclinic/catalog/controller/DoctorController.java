package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.DoctorQueryService;
import com.neusoft.cloudclinic.catalog.dto.DoctorDetailResponse;
import com.neusoft.cloudclinic.catalog.dto.DoctorSummaryResponse;
import com.neusoft.cloudclinic.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/catalog/doctors")
public class DoctorController {

    private final DoctorQueryService queryService;

    public DoctorController(DoctorQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public Result<List<DoctorSummaryResponse>> list(@RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Boolean canRegister,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.success(queryService.listDoctors(departmentId, canRegister, startDate, endDate));
    }

    @GetMapping("/{id}")
    public Result<DoctorDetailResponse> detail(@PathVariable Long id) {
        return Result.success(queryService.getDoctor(id));
    }
}
