package com.neusoft.cloudclinic.common.dto;

import com.neusoft.cloudclinic.common.domain.ArchiveImpact;

public record OpsEventCommandRequest(
        String serviceName,
        String reason,
        String operator,
        String tenant,
        String subscriberService,
        String handlerName,
        ArchiveImpact archiveImpact,
        String skipReason) {
}
