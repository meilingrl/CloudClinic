package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.InvoiceStatus;

import java.time.LocalDateTime;

public record InvoiceResponse(Long id, String invoiceNo, Long chargeBillId, InvoiceStatus status,
        LocalDateTime issuedAt, Integer printedCount, LocalDateTime lastPrintedAt, Long version) {
}
