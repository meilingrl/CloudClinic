package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.NotBlank;

public record CloseRefundRequest(@NotBlank String reason, String operatorId, Boolean allowArchive) {
}
