package com.neusoft.cloudclinic.billing.dto;

import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(Long id, String refundNo, Long chargeBillId, Long paymentRecordId,
        BillingBusinessType businessType, Long businessId, Long patientId, BigDecimal amount,
        RefundStatus status, String reason, String rejectReason, String manualCloseReason,
        Boolean allowArchive, LocalDateTime appliedAt, LocalDateTime processedAt,
        LocalDateTime closedAt, Long version) {
}
