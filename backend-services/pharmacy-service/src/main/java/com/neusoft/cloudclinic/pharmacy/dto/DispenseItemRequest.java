package com.neusoft.cloudclinic.pharmacy.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record DispenseItemRequest(Long drugId,
        @NotBlank String drugName,
        String dosage,
        String usageMethod,
        String frequency,
        Integer durationDays,
        @NotNull @Min(1) Integer quantity,
        @NotNull BigDecimal unitPrice,
        BigDecimal amount,
        String remarks) {
}
