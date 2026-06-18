package com.neusoft.cloudclinic.ops.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.ops.domain.OpsCommandAudit;
import com.neusoft.cloudclinic.ops.domain.OpsQueryAudit;
import com.neusoft.cloudclinic.ops.domain.OpsTargetHealthSnapshot;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
import com.neusoft.cloudclinic.ops.dto.OpsAggregateResponse;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsCommandResponse;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.repository.OpsCommandAuditRepository;
import com.neusoft.cloudclinic.ops.repository.OpsQueryAuditRepository;
import com.neusoft.cloudclinic.ops.repository.OpsTargetHealthSnapshotRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpsAuditService {

    private final OpsQueryAuditRepository queryAuditRepository;
    private final OpsTargetHealthSnapshotRepository healthSnapshotRepository;
    private final OpsCommandAuditRepository commandAuditRepository;
    private final ObjectMapper objectMapper;

    public OpsAuditService(OpsQueryAuditRepository queryAuditRepository,
            OpsTargetHealthSnapshotRepository healthSnapshotRepository,
            OpsCommandAuditRepository commandAuditRepository,
            ObjectMapper objectMapper) {
        this.queryAuditRepository = queryAuditRepository;
        this.healthSnapshotRepository = healthSnapshotRepository;
        this.commandAuditRepository = commandAuditRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void recordAggregate(OpsEventStream stream, String traceId, OpsActorContext actor,
            OpsAggregateResponse response) {
        OpsQueryAudit queryAudit = new OpsQueryAudit();
        queryAudit.setStream(stream.pathSegment());
        queryAudit.setOperatorId(actor.operatorId());
        queryAudit.setOperatorRole(actor.operatorRole());
        queryAudit.setActorType(actor.actorType());
        queryAudit.setTenant(actor.tenant());
        queryAudit.setTraceId(traceId);
        queryAudit.setTargetCount(response.services().size());
        queryAudit.setDegraded(response.degraded());
        OpsQueryAudit savedQuery = queryAuditRepository.save(queryAudit);

        LocalDateTime checkedAt = LocalDateTime.now();
        response.services().stream().map(result -> {
            OpsTargetHealthSnapshot snapshot = new OpsTargetHealthSnapshot();
            snapshot.setQueryAudit(savedQuery);
            snapshot.setServiceName(result.serviceName());
            snapshot.setStream(stream.pathSegment());
            snapshot.setStatus(result.status().name());
            snapshot.setMessage(truncate(result.message(), 255));
            snapshot.setTenant(actor.tenant());
            snapshot.setTraceId(traceId);
            snapshot.setCheckedAt(checkedAt);
            return snapshot;
        }).forEach(healthSnapshotRepository::save);
    }

    @Transactional
    public void recordCommand(OpsEventStream stream, Long eventId, String action, OpsCommandRequest request,
            String traceId, String idempotencyKey, OpsActorContext actor, OpsCommandResponse response) {
        OpsCommandAudit audit = new OpsCommandAudit();
        audit.setStream(stream.pathSegment());
        audit.setEventId(eventId);
        audit.setAction(action);
        audit.setServiceName(request.serviceName());
        audit.setSubscriberService(request.subscriberService());
        audit.setHandlerName(request.handlerName());
        audit.setOperatorId(firstText(actor.operatorId(), request.operator()));
        audit.setOperatorRole(actor.operatorRole());
        audit.setActorType(actor.actorType());
        audit.setTenant(firstText(actor.tenant(), request.tenant()));
        audit.setTraceId(traceId);
        audit.setIdempotencyKey(idempotencyKey);
        audit.setRequestJson(toJson(request));
        audit.setResultStatus(response.status().name());
        audit.setResultMessage(truncate(response.message(), 255));
        audit.setResponseJson(toJson(response));
        commandAuditRepository.save(audit);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return "{\"serializationError\":\"" + e.getClass().getSimpleName() + "\"}";
        }
    }

    private String firstText(String primary, String fallback) {
        return hasText(primary) ? primary : fallback;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
