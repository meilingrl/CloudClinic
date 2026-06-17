package com.neusoft.cloudclinic.ops.dto;

import java.util.List;

public record OpsAggregateResponse(
        OpsEventStream stream,
        boolean degraded,
        List<OpsServiceEventResult> services) {

    public static OpsAggregateResponse of(OpsEventStream stream, List<OpsServiceEventResult> services) {
        boolean degraded = services.stream().anyMatch(item -> item.status() != OpsDownstreamStatus.OK);
        return new OpsAggregateResponse(stream, degraded, services);
    }
}
