package com.neusoft.cloudclinic.registration.dto;

import java.math.BigDecimal;

public record CreateChargeBillCommand(
        String businessType,
        Long businessId,
        Long patientId,
        BigDecimal amount,
        String itemName,
        String idempotencyKey) {
}
