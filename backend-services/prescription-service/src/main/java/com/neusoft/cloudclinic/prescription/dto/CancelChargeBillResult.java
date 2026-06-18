package com.neusoft.cloudclinic.prescription.dto;

public record CancelChargeBillResult(Long chargeBillId, String status, boolean cancelled) {
}
