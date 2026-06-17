package com.neusoft.cloudclinic.billing.dto;

public record CreateChargeBillResult(
        Long chargeBillId,
        String status,
        boolean created
) {
}
