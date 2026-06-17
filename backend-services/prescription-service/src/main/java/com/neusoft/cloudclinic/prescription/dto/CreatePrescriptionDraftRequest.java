package com.neusoft.cloudclinic.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreatePrescriptionDraftRequest(
        Long medicalOrderId,
        @NotNull Long visitCaseId,
        Long registrationId,
        @NotNull Long patientId,
        Long departmentId,
        String diagnosisSummary,
        Long templateId,
        @Valid @NotEmpty List<PrescriptionItemRequest> items) {
}
