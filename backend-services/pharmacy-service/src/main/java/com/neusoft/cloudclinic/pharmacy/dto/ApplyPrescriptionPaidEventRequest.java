package com.neusoft.cloudclinic.pharmacy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ApplyPrescriptionPaidEventRequest(
        String eventId,
        @NotNull Long prescriptionId,
        @NotBlank String prescriptionNo,
        Long medicalOrderId,
        @NotNull Long visitCaseId,
        Long registrationId,
        @NotNull Long patientId,
        Long doctorStaffId,
        Long departmentId,
        Long chargeBillId,
        Long paymentRecordId,
        BigDecimal paidAmount,
        LocalDateTime paidAt,
        @Valid @NotEmpty List<DispenseItemRequest> items,
        String traceId) {
}
