package com.neusoft.cloudclinic.registration.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRegistrationRequest(
        Long preConsultationSessionId,
        Long scheduleId,
        @NotNull Long departmentId,
        @NotBlank String departmentName,
        @NotNull Long doctorProfileId,
        Long doctorStaffId,
        @NotBlank String doctorName,
        String doctorTitle,
        @NotNull @FutureOrPresent LocalDate appointmentDate,
        @NotBlank String timeSlot,
        @NotNull @DecimalMin("0.00") BigDecimal registrationFee) {
}
