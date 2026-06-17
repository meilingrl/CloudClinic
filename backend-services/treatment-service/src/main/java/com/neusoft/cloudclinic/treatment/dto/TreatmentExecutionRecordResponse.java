package com.neusoft.cloudclinic.treatment.dto;

import java.time.LocalDateTime;

public record TreatmentExecutionRecordResponse(Long id, Long taskId, String executionContent,
        String materialsUsed, Long operatorStaffId, LocalDateTime recordedAt, Long version) {
}
