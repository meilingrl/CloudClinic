package com.neusoft.cloudclinic.treatment.dto;

import jakarta.validation.constraints.NotBlank;

public record CorrectTreatmentExecutionRecordRequest(@NotBlank String executionContent,
        String materialsUsed, @NotBlank String reason) {
}
