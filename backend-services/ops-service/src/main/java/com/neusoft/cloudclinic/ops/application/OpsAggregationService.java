package com.neusoft.cloudclinic.ops.application;

import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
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
    private final OpsAuditService auditService;
    private final IdempotencyService idempotencyService;

    public OpsAggregationService(OpsTargetProperties properties, OpsDownstreamClient downstreamClient,
            OpsAuditService auditService, IdempotencyService idempotencyService) {
        this.properties = properties;
        this.downstreamClient = downstreamClient;
        this.auditService = auditService;
        this.idempotencyService = idempotencyService;
    }

    public OpsAggregateResponse aggregate(OpsEventStream stream, String traceId, OpsActorContext actor) {
        OpsAggregateResponse response = OpsAggregateResponse.of(stream, properties.getTargets().stream()
                .map(target -> downstreamClient.fetch(target, stream, traceId, actor.tenant()))
                .toList());
        auditService.recordAggregate(stream, traceId, actor, response);
        return response;
    }

    public OpsCommandResponse replay(OpsEventStream stream, Long eventId, OpsCommandRequest request,
            String traceId, String idempotencyKey, OpsActorContext actor) {
        return command(stream, eventId, "replay", request, traceId, idempotencyKey, actor);
    }

    public OpsCommandResponse skip(OpsEventStream stream, Long eventId, OpsCommandRequest request,
            String traceId, String idempotencyKey, OpsActorContext actor) {
        return command(stream, eventId, "skip", request, traceId, idempotencyKey, actor);
    }

    private OpsCommandResponse command(OpsEventStream stream, Long eventId, String action, OpsCommandRequest request,
            String traceId, String idempotencyKey, OpsActorContext actor) {
        CommandIdempotencyRequest idempotencyRequest = new CommandIdempotencyRequest(stream.pathSegment(), eventId,
                action, request, traceId, actor);
        return idempotencyService.execute(idempotencyKey, "OPS_EVENT_" + action.toUpperCase(),
                request.serviceName() + ":" + stream.pathSegment() + ":" + eventId,
                idempotencyRequest, OpsCommandResponse.class,
                () -> executeCommand(stream, eventId, action, request, traceId, idempotencyKey, actor));
    }

    private OpsCommandResponse executeCommand(OpsEventStream stream, Long eventId, String action,
            OpsCommandRequest request, String traceId, String idempotencyKey, OpsActorContext actor) {
        OpsTargetProperties.Target target = findTarget(request.serviceName());
        OpsCommandResponse response;
        if (!target.isEnabled()) {
            response = OpsCommandResponse.degraded(target.getServiceName(), stream, eventId, action,
                    "target disabled");
        } else {
            response = downstreamClient.command(target, stream, eventId, action, request, traceId, idempotencyKey);
        }
        auditService.recordCommand(stream, eventId, action, request, traceId, idempotencyKey, actor, response);
        return response;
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

    private record CommandIdempotencyRequest(String stream, Long eventId, String action, OpsCommandRequest request,
            String traceId, OpsActorContext actor) {
    }
}
