package com.neusoft.cloudclinic.treatment.dto;

import java.time.LocalDateTime;

public record TreatmentManualReviewResponse(Long id, Long taskId, String resolution, String reason,
        String financialReference, Boolean allowArchive, Long resolvedByStaffId,
        LocalDateTime resolvedAt, Long version) {
}
