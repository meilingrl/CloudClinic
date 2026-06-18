package com.neusoft.cloudclinic.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplyMedicalTechPaymentSucceededCommand(
        String eventId,
        Long paymentRecordId,
        Long chargeBillId,
        String businessType,
        Long businessId,
        Long patientId,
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
}
