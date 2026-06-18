package com.neusoft.cloudclinic.pharmacy.dto;

import java.math.BigDecimal;

public record ApplyBillingRefundRequest(BigDecimal amount, String reason, String operatorId,
        String businessType, Long businessId) {
}
