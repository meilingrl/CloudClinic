package com.neusoft.cloudclinic.medicalrecord.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ApplyAiFinalRequest(
        @NotNull Long draftId,
        String aiRecordId,
        Boolean ragHit,
        Boolean aiDegraded,
        @Valid MedicalRecordContentRequest content) {
}
