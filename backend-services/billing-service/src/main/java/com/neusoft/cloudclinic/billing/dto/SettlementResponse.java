package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.SettlementStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SettlementResponse(Long id, LocalDate settlementDate, BigDecimal totalPaidAmount,
        BigDecimal totalRefundedAmount, Integer paymentCount, Integer refundCount, Integer invoiceCount,
        SettlementStatus status, LocalDateTime confirmedAt, String confirmedBy, Long version) {
}
