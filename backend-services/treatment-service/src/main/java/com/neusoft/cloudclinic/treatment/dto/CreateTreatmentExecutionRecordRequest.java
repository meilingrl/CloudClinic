package com.neusoft.cloudclinic.treatment.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTreatmentExecutionRecordRequest(@NotBlank String executionContent, String materialsUsed) {
}
