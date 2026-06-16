package com.neusoft.cloudclinic.common.event;

import java.time.LocalDateTime;

public class EventEnvelope<T> {

    private String eventId;
    private String eventType;
    private Integer eventVersion;
    private String producer;
    private LocalDateTime occurredAt;
    private String traceId;
    private String tenant;
    private String operatorId;
    private String operatorRole;
    private String businessType;
    private String businessId;
    private Integer aggregateVersion;
    private String idempotencyKey;
    private T payload;

    public EventEnvelope(String eventId, String eventType, Integer eventVersion,
            String producer, LocalDateTime occurredAt, String traceId,
            String tenant, String operatorId, String operatorRole,
            String businessType, String businessId, Integer aggregateVersion,
            String idempotencyKey, T payload) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.eventVersion = eventVersion;
        this.producer = producer;
        this.occurredAt = occurredAt;
        this.traceId = traceId;
        this.tenant = tenant;
        this.operatorId = operatorId;
        this.operatorRole = operatorRole;
        this.businessType = businessType;
        this.businessId = businessId;
        this.aggregateVersion = aggregateVersion;
        this.idempotencyKey = idempotencyKey;
        this.payload = payload;
    }

    public EventEnvelope() {}

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Integer getEventVersion() {
        return eventVersion;
    }

    public void setEventVersion(Integer eventVersion) {
        this.eventVersion = eventVersion;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getTenant() {
        return tenant;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorRole() {
        return operatorRole;
    }

    public void setOperatorRole(String operatorRole) {
        this.operatorRole = operatorRole;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public Integer getAggregateVersion() {
        return aggregateVersion;
    }

    public void setAggregateVersion(Integer aggregateVersion) {
        this.aggregateVersion = aggregateVersion;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }
}
