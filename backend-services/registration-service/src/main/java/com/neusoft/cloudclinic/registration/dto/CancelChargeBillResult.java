package com.neusoft.cloudclinic.registration.dto;

public record CancelChargeBillResult(Long chargeBillId, String status, boolean cancelled) {
}
