package com.neusoft.cloudclinic.auth.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ValidateTokenVersionRequest(
        @NotNull Long accountId,
        @NotBlank String activeRole,
        @NotBlank String tenant,
        @Min(0) long permissionsVersion,
        @Min(0) long tokenVersion) {
}
