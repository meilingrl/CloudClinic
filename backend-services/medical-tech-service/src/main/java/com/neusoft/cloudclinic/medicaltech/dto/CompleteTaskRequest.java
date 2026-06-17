package com.neusoft.cloudclinic.medicaltech.dto;

import jakarta.validation.constraints.NotBlank;

public record CompleteTaskRequest(@NotBlank String executionSummary) {
}
