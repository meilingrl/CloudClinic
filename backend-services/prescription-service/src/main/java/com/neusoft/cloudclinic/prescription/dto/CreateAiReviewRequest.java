package com.neusoft.cloudclinic.prescription.dto;

public record CreateAiReviewRequest(
        Long prescriptionId,
        Long reviewRecordId,
        String riskLevel,
        String medicationSuggestions,
        String interactionWarnings,
        String rawResult) {
}
