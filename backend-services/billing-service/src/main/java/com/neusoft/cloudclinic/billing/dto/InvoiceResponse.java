package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceResponse(Long id, String invoiceNo, Long chargeBillId, InvoiceStatus status,
        LocalDateTime issuedAt, Integer printedCount, LocalDateTime lastPrintedAt, BigDecimal invoiceAmount,
        Long version) {

    public InvoiceResponse(Long id, String invoiceNo, Long chargeBillId, InvoiceStatus status,
            LocalDateTime issuedAt, Integer printedCount, LocalDateTime lastPrintedAt, Long version) {
        this(id, invoiceNo, chargeBillId, status, issuedAt, printedCount, lastPrintedAt, BigDecimal.ZERO, version);
    }
}
