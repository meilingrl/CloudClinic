package com.neusoft.cloudclinic.pharmacy.dto;

import java.math.BigDecimal;

public record DispenseItemResponse(Long id, Long drugId, String drugName, String dosage,
        String usageMethod, String frequency, Integer durationDays, Integer quantity,
        BigDecimal unitPrice, BigDecimal amount, String remarks) {
}
