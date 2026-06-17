package com.neusoft.cloudclinic.patient.dto;

import jakarta.validation.constraints.NotBlank;

public record AppendPreConsultationMessageRequest(@NotBlank String content) {
}
