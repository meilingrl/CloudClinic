package com.neusoft.cloudclinic.prescription.dto;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionAiReviewStatus;
import java.time.LocalDateTime;

public record PrescriptionAiReviewResponse(Long id, Long prescriptionId, Long prescriptionVersion,
        PrescriptionAiReviewStatus reviewStatus, String riskLevel, String medicationSuggestions,
        String interactionWarnings, String rawResult, LocalDateTime reviewedAt, LocalDateTime boundAt,
        Long version) {
}
