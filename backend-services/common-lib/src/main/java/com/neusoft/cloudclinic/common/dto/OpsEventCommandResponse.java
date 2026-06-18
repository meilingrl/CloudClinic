package com.neusoft.cloudclinic.common.dto;

public record OpsEventCommandResponse(
        String stream,
        Long eventId,
        String action,
        String recordKind,
        String eventKey,
        String subscriberService,
        String handlerName,
        String status,
        Boolean manualSkip,
        String skipReason) {
}
