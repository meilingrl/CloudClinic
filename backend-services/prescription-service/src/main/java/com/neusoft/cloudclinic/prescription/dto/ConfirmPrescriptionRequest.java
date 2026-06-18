package com.neusoft.cloudclinic.prescription.dto;

import jakarta.validation.constraints.NotNull;

public record ConfirmPrescriptionRequest(@NotNull Long aiReviewRecordId, String manualOverrideReason,
        String approvalReference) {
}
