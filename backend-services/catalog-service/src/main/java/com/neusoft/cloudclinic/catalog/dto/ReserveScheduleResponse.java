package com.neusoft.cloudclinic.catalog.dto;

public record ReserveScheduleResponse(Boolean reserved, String unavailableReason, ScheduleSnapshotResponse schedule,
        DepartmentResponse department, DoctorSummaryResponse doctor) {
}
