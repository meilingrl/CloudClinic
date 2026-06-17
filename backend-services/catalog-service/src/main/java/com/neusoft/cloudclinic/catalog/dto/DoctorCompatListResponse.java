package com.neusoft.cloudclinic.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

public record DoctorCompatListResponse(Long doctorId, String doctorName, Long departmentId, String departmentName,
        String title, String specialty, BigDecimal registrationFee, Boolean canRegister,
        List<ScheduleSnapshotResponse> availableSchedules) {
}
