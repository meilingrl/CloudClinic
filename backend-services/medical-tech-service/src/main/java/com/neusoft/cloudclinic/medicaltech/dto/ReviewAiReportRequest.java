package com.neusoft.cloudclinic.medicaltech.dto;

import jakarta.validation.constraints.NotNull;

public record ReviewAiReportRequest(@NotNull Boolean approved, String reviewComment) {
}
