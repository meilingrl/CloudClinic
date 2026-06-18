package com.neusoft.cloudclinic.ops.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "ops_command_audit", indexes = {
        @Index(name = "idx_ops_command_audit_stream_event", columnList = "stream, event_id"),
        @Index(name = "idx_ops_command_audit_service_action", columnList = "service_name, action"),
        @Index(name = "idx_ops_command_audit_operator_id", columnList = "operator_id")
})
public class OpsCommandAudit extends OpsAuditedEntity {

    @Column(name = "stream", nullable = false, length = 32)
    private String stream;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "action", nullable = false, length = 32)
    private String action;

    @Column(name = "service_name", nullable = false, length = 64)
    private String serviceName;

    @Column(name = "subscriber_service", length = 64)
    private String subscriberService;

    @Column(name = "handler_name", length = 128)
    private String handlerName;

    @Column(name = "operator_id", length = 64)
    private String operatorId;

    @Column(name = "operator_role", length = 32)
    private String operatorRole;

    @Column(name = "actor_type", nullable = false, length = 32)
    private String actorType;

    @Column(name = "tenant", length = 64)
    private String tenant;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "request_json", columnDefinition = "TEXT")
    private String requestJson;

    @Column(name = "result_status", nullable = false, length = 32)
    private String resultStatus;

    @Column(name = "result_message", length = 255)
    private String resultMessage;

    @Column(name = "response_json", columnDefinition = "TEXT")
    private String responseJson;

    public String getStream() {
        return stream;
    }

    public void setStream(String stream) {
        this.stream = stream;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getSubscriberService() {
        return subscriberService;
    }

    public void setSubscriberService(String subscriberService) {
        this.subscriberService = subscriberService;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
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

    public String getActorType() {
        return actorType;
    }

    public void setActorType(String actorType) {
        this.actorType = actorType;
    }

    public String getTenant() {
        return tenant;
    }

    public void setTenant(String tenant) {
        this.tenant = tenant;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getRequestJson() {
        return requestJson;
    }

    public void setRequestJson(String requestJson) {
        this.requestJson = requestJson;
    }

    public String getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public String getResponseJson() {
        return responseJson;
    }

    public void setResponseJson(String responseJson) {
        this.responseJson = responseJson;
    }
}
