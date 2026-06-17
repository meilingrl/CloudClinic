package com.neusoft.cloudclinic.medicaltech.dto;

import com.neusoft.cloudclinic.medicaltech.domain.MedicalTechTaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
        String itemName) {

    public MedicalTechTaskType taskType() {
        return MedicalTechTaskType.valueOf(businessType);
    }
}
