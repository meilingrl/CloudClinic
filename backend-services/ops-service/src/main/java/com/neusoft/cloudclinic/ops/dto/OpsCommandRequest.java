package com.neusoft.cloudclinic.ops.dto;

import jakarta.validation.constraints.NotBlank;

public record OpsCommandRequest(
        @NotBlank String serviceName,
        String reason,
        String operator,
        String tenant,
        String subscriberService,
        String handlerName,
        String archiveImpact,
        String skipReason) {

    public OpsCommandRequest(String serviceName, String reason, String operator, String tenant) {
        this(serviceName, reason, operator, tenant, null, null, null, null);
    }
}
