package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectRefundRequest(@NotBlank String rejectReason, String operatorId) {
}
