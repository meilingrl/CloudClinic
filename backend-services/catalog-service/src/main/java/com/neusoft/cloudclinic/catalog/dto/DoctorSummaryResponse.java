package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.StaffStatus;

import java.math.BigDecimal;
import java.util.List;

public record DoctorSummaryResponse(Long doctorProfileId, Long staffId, String staffNo, String doctorName,
        Long departmentId, String departmentName, String title, String specialty, BigDecimal registrationFee,
        Integer consultationCapacity, Boolean canRegister, StaffStatus status,
        List<ScheduleSnapshotResponse> availableSchedules) {
}
