package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleTimeSlot;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ScheduleSnapshotResponse(Long scheduleId, Long doctorProfileId, Long staffId, String doctorName,
        Long departmentId, String departmentName, LocalDate scheduleDate, ScheduleTimeSlot timeSlot,
        Integer totalQuota, Integer remainingQuota, BigDecimal registrationFee, ScheduleStatus status, Long version) {
}
