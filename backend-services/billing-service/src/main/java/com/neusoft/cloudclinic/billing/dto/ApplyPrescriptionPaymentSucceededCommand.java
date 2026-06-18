package com.neusoft.cloudclinic.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplyPrescriptionPaymentSucceededCommand(
        String eventId,
        Long paymentRecordId,
        Long chargeBillId,
        String businessType,
        Long businessId,
        Long patientId,
        BigDecimal paidAmount,
        LocalDateTime paidAt,
        String traceId) {
}
