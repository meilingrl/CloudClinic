package com.neusoft.cloudclinic.prescription.dto;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PrescriptionPaymentResponse(Long id, Long chargeBillId, Long paymentRecordId,
        PrescriptionPaymentStatus paymentStatus, BigDecimal paidAmount, LocalDateTime paidAt) {
}
