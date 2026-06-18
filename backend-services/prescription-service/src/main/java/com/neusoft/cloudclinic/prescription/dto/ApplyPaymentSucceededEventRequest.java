package com.neusoft.cloudclinic.prescription.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplyPaymentSucceededEventRequest(
        String eventId,
        @NotNull Long paymentRecordId,
        @NotNull Long chargeBillId,
        @NotBlank String businessType,
        @NotNull Long businessId,
        @NotNull Long patientId,
        BigDecimal paidAmount,
        LocalDateTime paidAt,
        String traceId) {
}
