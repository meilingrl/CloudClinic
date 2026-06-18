package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ConfirmSettlementAdjustmentRequest(@NotNull BigDecimal adjustmentAmount,
        @Size(max = 512) String reason, String operatorId) {
}
