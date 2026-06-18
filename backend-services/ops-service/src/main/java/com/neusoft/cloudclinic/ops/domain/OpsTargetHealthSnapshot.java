package com.neusoft.cloudclinic.ops.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "ops_target_health_snapshot", indexes = {
        @Index(name = "idx_ops_target_health_snapshot_service_stream", columnList = "service_name, stream"),
        @Index(name = "idx_ops_target_health_snapshot_status", columnList = "status")
})
public class OpsTargetHealthSnapshot extends OpsAuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "query_audit_id", nullable = false)
    private OpsQueryAudit queryAudit;

    @Column(name = "service_name", nullable = false, length = 64)
    private String serviceName;

    @Column(name = "stream", nullable = false, length = 32)
    private String stream;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "message", length = 255)
    private String message;

    @Column(name = "tenant", length = 64)
    private String tenant;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    public OpsQueryAudit getQueryAudit() {
        return queryAudit;
    }

    public void setQueryAudit(OpsQueryAudit queryAudit) {
        this.queryAudit = queryAudit;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getStream() {
        return stream;
    }

    public void setStream(String stream) {
        this.stream = stream;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }
}
