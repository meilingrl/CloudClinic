package com.neusoft.cloudclinic.ops.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record OpsCommandResponse(
        String serviceName,
        OpsEventStream stream,
        Long eventId,
        String action,
        OpsDownstreamStatus status,
        JsonNode data,
        String message) {

    public static OpsCommandResponse degraded(String serviceName, OpsEventStream stream, Long eventId,
            String action, String message) {
        return new OpsCommandResponse(serviceName, stream, eventId, action, OpsDownstreamStatus.DEGRADED, null,
                message);
    }

    public static OpsCommandResponse ok(String serviceName, OpsEventStream stream, Long eventId,
            String action, JsonNode data) {
        return new OpsCommandResponse(serviceName, stream, eventId, action, OpsDownstreamStatus.OK, data, "ok");
    }
}
