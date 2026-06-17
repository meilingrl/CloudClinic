package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateSettlementRequest(@NotNull LocalDate settlementDate) {
}
