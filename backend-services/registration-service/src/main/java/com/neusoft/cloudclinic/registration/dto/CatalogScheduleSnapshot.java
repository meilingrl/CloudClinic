package com.neusoft.cloudclinic.registration.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CatalogScheduleSnapshot(Long scheduleId, Long doctorProfileId, Long staffId, String doctorName,
        Long departmentId, String departmentName, LocalDate scheduleDate, String timeSlot, Integer totalQuota,
        Integer remainingQuota, BigDecimal registrationFee, String status, Long version) {
}
