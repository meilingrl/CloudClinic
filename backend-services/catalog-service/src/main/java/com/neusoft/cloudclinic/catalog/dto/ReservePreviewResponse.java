package com.neusoft.cloudclinic.catalog.dto;

public record ReservePreviewResponse(Boolean available, String unavailableReason, ScheduleSnapshotResponse schedule,
        DepartmentResponse department, DoctorSummaryResponse doctor) {
}
