package com.neusoft.cloudclinic.ai.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.domain.OutboxStatus;
import com.neusoft.cloudclinic.common.event.EventEnvelope;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class AiOutboxEventPublisher {

    private static final String PRODUCER = "ai-service";
    private static final String TOPIC = "cloudclinic.ai";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    AiOutboxEventPublisher(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    void publish(String eventType, String aggregateType, Long aggregateId, Long aggregateVersion,
            String routingKey, String businessType, String businessId, String operatorId,
            String traceId, String idempotencyKey, Map<String, Object> payload) {
        String eventId = UUID.randomUUID().toString();
        int version = aggregateVersion == null || aggregateVersion > Integer.MAX_VALUE
                ? 0 : aggregateVersion.intValue();
        EventEnvelope<Map<String, Object>> envelope = new EventEnvelope<>(
                eventId, eventType, 1, PRODUCER, LocalDateTime.now(), traceId, null, operatorId,
                null, businessType, businessId, version,
                idempotencyKey == null || idempotencyKey.isBlank() ? eventId : idempotencyKey, payload);

        OutboxEvent event = new OutboxEvent();
        event.setEventId(eventId);
        event.setEventType(eventType);
        event.setEventVersion(1);
        event.setTopic(TOPIC);
        event.setRoutingKey(routingKey);
        event.setAggregateType(aggregateType);
        event.setAggregateId(String.valueOf(aggregateId));
        event.setAggregateVersion(version);
        event.setPayloadJson(writeEnvelope(envelope));
        event.setStatus(OutboxStatus.NEW);
        event.setRetryCount(0);
        event.setTraceId(traceId);
        outboxEventRepository.save(event);
    }

    private String writeEnvelope(EventEnvelope<Map<String, Object>> envelope) {
        try {
            return objectMapper.writeValueAsString(envelope);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "ai outbox event serialize failed");
        }
    }
}
