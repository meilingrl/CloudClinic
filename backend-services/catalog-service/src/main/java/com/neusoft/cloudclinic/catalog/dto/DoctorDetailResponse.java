package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.StaffStatus;

import java.math.BigDecimal;
import java.util.List;

public record DoctorDetailResponse(Long doctorProfileId, Long staffId, String staffNo, String doctorName,
        Long departmentId, String departmentName, String title, String phone, String specialty, String introduction,
        BigDecimal registrationFee, Integer consultationCapacity, Boolean canRegister, StaffStatus status,
        List<ScheduleSnapshotResponse> schedules) {
}
