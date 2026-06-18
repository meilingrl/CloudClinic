package com.neusoft.cloudclinic.common.dto;

import com.neusoft.cloudclinic.common.domain.ArchiveImpact;
import java.time.LocalDateTime;

public record OpsEventRecordResponse(
        Long id,
        String recordKind,
        String eventId,
        String eventType,
        String subscriberService,
        String handlerName,
        String sourceService,
        String aggregateType,
        String aggregateId,
        String status,
        Integer retryCount,
        String lastError,
        String traceId,
        Boolean manualSkip,
        String skipReason,
        ArchiveImpact archiveImpact,
        LocalDateTime nextRetryAt,
        LocalDateTime processedAt,
        LocalDateTime skippedAt) {
}
