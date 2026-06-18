package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApplyRegistrationPaymentSucceededCommand(
        @NotBlank String eventId,
        @NotNull Long registrationId,
        @NotNull Long chargeBillId,
        @NotNull Long paymentRecordId,
        String traceId) {
}
