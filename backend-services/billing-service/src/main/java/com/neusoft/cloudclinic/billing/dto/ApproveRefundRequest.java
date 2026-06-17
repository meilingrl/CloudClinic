package com.neusoft.cloudclinic.billing.dto;

public record ApproveRefundRequest(String operatorId, String note, Boolean simulateFailure) {
}
