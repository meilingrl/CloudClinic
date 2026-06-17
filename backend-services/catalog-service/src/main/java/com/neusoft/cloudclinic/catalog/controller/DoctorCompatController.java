package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.DoctorQueryService;
import com.neusoft.cloudclinic.catalog.dto.DoctorCompatListResponse;
import com.neusoft.cloudclinic.catalog.dto.DoctorDetailResponse;
import com.neusoft.cloudclinic.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctor")
public class DoctorCompatController {

    private final DoctorQueryService queryService;

    public DoctorCompatController(DoctorQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/list")
    public Result<List<DoctorCompatListResponse>> listCompat(@RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) LocalDate date) {
        return Result.success(queryService.listDoctorCompat(departmentId, date));
    }

    @GetMapping("/detail")
    public Result<DoctorDetailResponse> detailCompat(@RequestParam(name = "doctorId") Long doctorId) {
        return Result.success(queryService.getDoctorCompat(doctorId));
    }
}
