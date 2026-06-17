package com.neusoft.cloudclinic.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentRecordId,
        String paymentNo,
        Long chargeBillId,
        BigDecimal amount,
        String status,
        LocalDateTime paidAt
) {
}
