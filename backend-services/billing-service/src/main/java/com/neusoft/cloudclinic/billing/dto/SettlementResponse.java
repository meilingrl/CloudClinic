package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.SettlementStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SettlementResponse(Long id, LocalDate settlementDate, BigDecimal totalPaidAmount,
        BigDecimal totalRefundedAmount, BigDecimal totalManualClosedRefundAmount, BigDecimal totalInvoiceAmount,
        BigDecimal adjustmentAmount, Integer paymentCount, Integer refundCount, Integer manualClosedRefundCount,
        Integer invoiceCount, SettlementStatus status, LocalDateTime confirmedAt, String confirmedBy,
        LocalDateTime adjustmentConfirmedAt, String adjustmentConfirmedBy, String adjustmentReason,
        LocalDateTime exportedAt, String exportedBy, String exportFormat, Integer exportCount, Long version) {

    public SettlementResponse(Long id, LocalDate settlementDate, BigDecimal totalPaidAmount,
            BigDecimal totalRefundedAmount, Integer paymentCount, Integer refundCount, Integer invoiceCount,
            SettlementStatus status, LocalDateTime confirmedAt, String confirmedBy, Long version) {
        this(id, settlementDate, totalPaidAmount, totalRefundedAmount, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, paymentCount, refundCount, 0, invoiceCount, status, confirmedAt, confirmedBy,
                null, null, null, null, null, null, 0, version);
    }
}
