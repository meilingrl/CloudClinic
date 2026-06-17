package com.neusoft.cloudclinic.pharmacy.dto;

import com.neusoft.cloudclinic.pharmacy.domain.PharmacyReturnStatus;

import java.time.LocalDateTime;

public record PharmacyReturnResponse(Long id, String returnNo, Long dispenseOrderId, Long prescriptionId,
        Long patientId, Long chargeBillId, Long paymentRecordId, Long refundRecordId, String reason,
        PharmacyReturnStatus status, Long requestedByStaffId, LocalDateTime requestedAt,
        Long completedByStaffId, LocalDateTime completedAt, Long version) {
}
