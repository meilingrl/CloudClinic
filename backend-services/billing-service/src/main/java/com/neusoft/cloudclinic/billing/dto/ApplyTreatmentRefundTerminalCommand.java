package com.neusoft.cloudclinic.billing.dto;

import java.math.BigDecimal;

public record ApplyTreatmentRefundTerminalCommand(
        String eventId,
        String eventType,
        Long refundId,
        Long chargeBillId,
        Long paymentRecordId,
        String businessType,
        Long businessId,
        Long patientId,
        BigDecimal amount,
        String status,
        String sourceService,
        String sourceEventId,
        String traceId
) {
}
