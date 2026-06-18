package com.neusoft.cloudclinic.outpatient.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ApplyRegistrationPaidEventRequest(
        String eventId,
        @NotNull Long registrationId,
        @NotNull Long patientId,
        @NotNull Long departmentId,
        String departmentName,
        @NotNull Long doctorProfileId,
        Long doctorStaffId,
        String doctorName,
        @NotNull LocalDate appointmentDate,
        Long chargeBillId,
        Long paymentRecordId,
        Long queueTicketId,
        String sourcePaymentEventId,
        String traceId) {
}
