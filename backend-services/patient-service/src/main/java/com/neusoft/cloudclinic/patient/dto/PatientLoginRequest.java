package com.neusoft.cloudclinic.patient.dto;

import jakarta.validation.constraints.NotBlank;

public record PatientLoginRequest(@NotBlank String username, @NotBlank String password) {
}
