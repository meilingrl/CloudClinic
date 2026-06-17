package com.neusoft.cloudclinic.registration.dto;

import jakarta.validation.constraints.NotNull;

public record ApplyPaymentSucceededRequest(
        @NotNull Long registrationId,
        Long chargeBillId,
        String paymentRecordId,
        String traceId) {
}
