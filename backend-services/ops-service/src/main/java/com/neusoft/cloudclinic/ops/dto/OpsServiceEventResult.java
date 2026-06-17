package com.neusoft.cloudclinic.ops.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record OpsServiceEventResult(
        String serviceName,
        OpsEventStream stream,
        OpsDownstreamStatus status,
        JsonNode data,
        String message) {

    public static OpsServiceEventResult disabled(String serviceName, OpsEventStream stream) {
        return new OpsServiceEventResult(serviceName, stream, OpsDownstreamStatus.DISABLED, null, "target disabled");
    }

    public static OpsServiceEventResult degraded(String serviceName, OpsEventStream stream, String message) {
        return new OpsServiceEventResult(serviceName, stream, OpsDownstreamStatus.DEGRADED, null, message);
    }

    public static OpsServiceEventResult ok(String serviceName, OpsEventStream stream, JsonNode data) {
        return new OpsServiceEventResult(serviceName, stream, OpsDownstreamStatus.OK, data, "ok");
    }
}
