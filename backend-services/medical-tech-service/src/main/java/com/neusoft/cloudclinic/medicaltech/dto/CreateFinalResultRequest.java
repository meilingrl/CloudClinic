package com.neusoft.cloudclinic.medicaltech.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateFinalResultRequest(@NotBlank String resultContent, String conclusion) {
}
