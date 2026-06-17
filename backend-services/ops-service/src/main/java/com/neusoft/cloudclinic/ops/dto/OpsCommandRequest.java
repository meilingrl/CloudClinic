package com.neusoft.cloudclinic.ops.dto;

import jakarta.validation.constraints.NotBlank;

public record OpsCommandRequest(
        @NotBlank String serviceName,
        String reason,
        String operator,
        String tenant) {
}
