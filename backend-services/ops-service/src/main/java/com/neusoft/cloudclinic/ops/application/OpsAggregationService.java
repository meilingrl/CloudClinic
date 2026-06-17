package com.neusoft.cloudclinic.ops.application;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsAggregateResponse;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsCommandResponse;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.infrastructure.OpsDownstreamClient;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OpsAggregationService {

    private final OpsTargetProperties properties;
    private final OpsDownstreamClient downstreamClient;

    public OpsAggregationService(OpsTargetProperties properties, OpsDownstreamClient downstreamClient) {
        this.properties = properties;
        this.downstreamClient = downstreamClient;
    }

    public OpsAggregateResponse aggregate(OpsEventStream stream, String traceId, String tenant) {
        return OpsAggregateResponse.of(stream, properties.getTargets().stream()
                .map(target -> downstreamClient.fetch(target, stream, traceId, tenant))
                .toList());
    }

    public OpsCommandResponse replay(OpsEventStream stream, Long eventId, OpsCommandRequest request,
            String traceId, String idempotencyKey) {
        return command(stream, eventId, "replay", request, traceId, idempotencyKey);
    }

    public OpsCommandResponse skip(OpsEventStream stream, Long eventId, OpsCommandRequest request,
            String traceId, String idempotencyKey) {
        return command(stream, eventId, "skip", request, traceId, idempotencyKey);
    }

    private OpsCommandResponse command(OpsEventStream stream, Long eventId, String action, OpsCommandRequest request,
            String traceId, String idempotencyKey) {
        OpsTargetProperties.Target target = findTarget(request.serviceName());
        if (!target.isEnabled()) {
            return OpsCommandResponse.degraded(target.getServiceName(), stream, eventId, action, "target disabled");
        }
        return downstreamClient.command(target, stream, eventId, action, request, traceId, idempotencyKey);
    }

    private OpsTargetProperties.Target findTarget(String serviceName) {
        return properties.getTargets().stream()
                .filter(target -> target.getServiceName().equals(serviceName))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_FAILED, "Unknown ops target service"));
    }

    public List<String> targetServiceNames() {
        return properties.getTargets().stream().map(OpsTargetProperties.Target::getServiceName).toList();
    }
}
