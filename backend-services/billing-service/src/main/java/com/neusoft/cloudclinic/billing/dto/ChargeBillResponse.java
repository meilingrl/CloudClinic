package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ChargeBillResponse(
        Long id,
        String billNo,
        BillingBusinessType businessType,
        Long businessId,
        Long patientId,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        ChargeBillStatus status,
        LocalDateTime paidAt,
        Long version
) {
}
