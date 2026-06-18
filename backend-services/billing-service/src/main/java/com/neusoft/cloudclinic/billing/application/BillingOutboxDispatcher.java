package com.neusoft.cloudclinic.billing.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.billing.dto.ApplyRegistrationPaymentSucceededCommand;
import com.neusoft.cloudclinic.billing.infrastructure.registration.RegistrationServiceClient;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.domain.OutboxStatus;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingOutboxDispatcher {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final RegistrationServiceClient registrationServiceClient;

    public BillingOutboxDispatcher(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper,
            RegistrationServiceClient registrationServiceClient) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.registrationServiceClient = registrationServiceClient;
    }

    @Transactional
    public int dispatchNewEvents() {
        return dispatch(outboxEventRepository.findByStatus(OutboxStatus.NEW));
    }

    int dispatch(List<OutboxEvent> events) {
        int published = 0;
        for (OutboxEvent event : events) {
            if (!supports(event)) {
                continue;
            }
            event.setStatus(OutboxStatus.PUBLISHING);
            try {
                dispatchPaymentSucceeded(event);
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(LocalDateTime.now());
                published++;
            } catch (RuntimeException ex) {
                event.setStatus(OutboxStatus.PARTIAL_FAILED);
                event.setRetryCount(event.getRetryCount() == null ? 1 : event.getRetryCount() + 1);
                event.setNextRetryAt(LocalDateTime.now().plusMinutes(1));
            }
        }
        return published;
    }

    private boolean supports(OutboxEvent event) {
        if (!"PaymentSucceededEvent".equals(event.getEventType())) {
            return false;
        }
        JsonNode envelope = readJson(event.getPayloadJson());
        return "REGISTRATION".equals(text(envelope.path("payload"), "businessType"));
    }

    private void dispatchPaymentSucceeded(OutboxEvent event) {
        JsonNode envelope = readJson(event.getPayloadJson());
        JsonNode payload = envelope.path("payload");
        registrationServiceClient.applyPaymentSucceeded(new ApplyRegistrationPaymentSucceededCommand(
                text(envelope, "eventId"),
                longValue(payload, "businessId"),
                longValue(payload, "chargeBillId"),
                longValue(payload, "paymentRecordId"),
                coalesce(text(envelope, "traceId"), text(payload, "traceId"))));
    }

    private JsonNode readJson(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "billing outbox event parse failed");
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }

    private String coalesce(String first, String second) {
        return first == null || first.isBlank() ? second : first;
    }

    private Long longValue(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "missing outbox payload field: " + field);
        }
        if (value.isNumber()) {
            return value.asLong();
        }
        try {
            return Long.valueOf(value.asText());
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "invalid outbox payload field: " + field);
        }
    }
}
