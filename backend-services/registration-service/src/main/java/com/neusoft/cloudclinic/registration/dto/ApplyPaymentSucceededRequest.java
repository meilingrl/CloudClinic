package com.neusoft.cloudclinic.registration.dto;

import jakarta.validation.constraints.NotNull;

public record ApplyPaymentSucceededRequest(
        String eventId,
        @NotNull Long registrationId,
        Long chargeBillId,
        Long paymentRecordId,
        String traceId) {
}
