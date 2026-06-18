package com.neusoft.cloudclinic.medicalrecord.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record AiStreamCompletedEventRequest(
        @NotBlank String eventId,
        @NotBlank String eventType,
        @NotBlank String producer,
        String traceId,
        String businessType,
        String businessId,
        Integer aggregateVersion,
        String idempotencyKey,
        @NotBlank String scene,
        Long aiRecordId,
        String aiRecordNo,
        Long streamSessionId,
        String streamSessionNo,
        Long patientId,
        Long operatorStaffId,
        String finalText,
        Map<String, Object> finalResult,
        Boolean ragHit,
        Boolean aiDegraded,
        Map<String, Object> metadata) {
}
