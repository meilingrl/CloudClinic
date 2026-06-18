package com.neusoft.cloudclinic.prescription.dto;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentStatus;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionRefundStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PrescriptionPaymentResponse(Long id, Long chargeBillId, Long paymentRecordId,
        PrescriptionPaymentStatus paymentStatus, BigDecimal paidAmount, LocalDateTime paidAt,
        Long refundRecordId, PrescriptionRefundStatus refundStatus, BigDecimal refundedAmount,
        LocalDateTime refundedAt, String refundSourceEventId) {
}
