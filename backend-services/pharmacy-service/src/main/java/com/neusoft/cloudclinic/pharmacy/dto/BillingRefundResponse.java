package com.neusoft.cloudclinic.pharmacy.dto;

import java.math.BigDecimal;

public record BillingRefundResponse(Long id, String refundNo, Long chargeBillId, Long paymentRecordId,
        String businessType, Long businessId, Long patientId, BigDecimal amount, String status) {
}
