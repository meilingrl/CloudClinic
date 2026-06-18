package com.neusoft.cloudclinic.ops.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "ops_query_audit", indexes = {
        @Index(name = "idx_ops_query_audit_stream_created_at", columnList = "stream, created_at"),
        @Index(name = "idx_ops_query_audit_operator_id", columnList = "operator_id")
})
public class OpsQueryAudit extends OpsAuditedEntity {

    @Column(name = "stream", nullable = false, length = 32)
    private String stream;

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

    @Column(name = "target_count", nullable = false)
    private Integer targetCount;

    @Column(name = "degraded", nullable = false)
    private Boolean degraded;

    public String getStream() {
        return stream;
    }

    public void setStream(String stream) {
        this.stream = stream;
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

    public Integer getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(Integer targetCount) {
        this.targetCount = targetCount;
    }

    public Boolean getDegraded() {
        return degraded;
    }

    public void setDegraded(Boolean degraded) {
        this.degraded = degraded;
    }
}
