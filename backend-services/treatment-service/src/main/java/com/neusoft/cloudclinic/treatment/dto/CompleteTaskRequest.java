package com.neusoft.cloudclinic.treatment.dto;

import jakarta.validation.constraints.NotBlank;

public record CompleteTaskRequest(@NotBlank String executionSummary, String materialsUsed) {
}
