package com.neusoft.cloudclinic.billing.dto;

public record CancelChargeBillResult(Long chargeBillId, String status, boolean cancelled) {
}
