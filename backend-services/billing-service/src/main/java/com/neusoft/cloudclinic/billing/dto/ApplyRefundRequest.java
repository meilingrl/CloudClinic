package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ApplyRefundRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String reason,
        String operatorId,
        String businessType,
        Long businessId
) {
}
