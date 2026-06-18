package com.neusoft.cloudclinic.registration.dto;

import java.math.BigDecimal;

public record CreateChargeBillCommand(
        String businessType,
        Long businessId,
        Long patientId,
        BigDecimal amount,
        String itemName,
        Long medicalOrderId,
        Long visitCaseId,
        Long registrationId,
        Long itemId,
        Long doctorStaffId,
        Long doctorProfileId,
        Long departmentId,
        String departmentName,
        String idempotencyKey) {

    public CreateChargeBillCommand(String businessType, Long businessId, Long patientId, BigDecimal amount,
            String itemName, String idempotencyKey) {
        this(businessType, businessId, patientId, amount, itemName, null, null, null, null, null, null, null, null,
                idempotencyKey);
    }
}
