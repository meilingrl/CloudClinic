package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateChargeBillRequest(
        @NotBlank String businessType,
        @NotNull Long businessId,
        @NotNull Long patientId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String itemName,
        Long medicalOrderId,
        Long visitCaseId,
        Long registrationId,
        Long itemId,
        Long doctorStaffId,
        Long doctorProfileId,
        Long departmentId,
        String departmentName,
        String idempotencyKey
) {
}
