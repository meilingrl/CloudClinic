package com.neusoft.cloudclinic.medicaltech.dto;

import com.neusoft.cloudclinic.medicaltech.domain.MedicalTechTaskType;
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
        Long medicalOrderId,
        Long visitCaseId,
        Long registrationId,
        Long itemId,
        String itemName,
        Long doctorStaffId,
        Long doctorProfileId,
        Long departmentId,
        String departmentName,
        BigDecimal paidAmount,
        LocalDateTime paidAt,
        String traceId) {

    public MedicalTechTaskType taskType() {
        return MedicalTechTaskType.valueOf(businessType);
    }
}
