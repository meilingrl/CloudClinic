package com.neusoft.cloudclinic.medicaltech.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAiPreliminaryReportRequest(@NotBlank String reportContent, String source) {
}
