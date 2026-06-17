package com.neusoft.cloudclinic.treatment.dto;

import com.neusoft.cloudclinic.treatment.domain.TreatmentExecutionRecordStatus;

import java.time.LocalDateTime;

public record TreatmentExecutionRecordResponse(Long id, Long taskId, String executionContent,
        String materialsUsed, Long operatorStaffId, TreatmentExecutionRecordStatus recordStatus,
        Long correctedByRecordId, String correctionReason, LocalDateTime recordedAt, Long version) {
}
