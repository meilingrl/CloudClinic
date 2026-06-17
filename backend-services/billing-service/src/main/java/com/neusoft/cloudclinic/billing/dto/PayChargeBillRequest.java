package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotBlank;

public record PayChargeBillRequest(
        @NotBlank String paymentMethod,
        String operatorSource,
        String traceId
) {
}
