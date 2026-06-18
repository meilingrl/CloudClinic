package com.neusoft.cloudclinic.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "inbox_event",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_inbox_event_event_handler",
        columnNames = {"event_id", "handler_name"}
    ),
    indexes = {
        @Index(name = "idx_inbox_event_event_id", columnList = "event_id"),
        @Index(name = "idx_inbox_event_status", columnList = "status")
    }
)
public class InboxEvent extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "handler_name", nullable = false, length = 128)
    private String handlerName;

    @Column(name = "source_service", nullable = false, length = 64)
    private String sourceService;

    @Column(name = "aggregate_id", nullable = false, length = 64)
    private String aggregateId;

    @Column(name = "aggregate_version", nullable = false)
    private Integer aggregateVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private InboxStatus status;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "trace_id", length = 64)
    private String traceId;

    @Column(name = "manual_skip", nullable = false)
    private Boolean manualSkip;

    @Column(name = "skip_reason", length = 512)
    private String skipReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "archive_impact", length = 32)
    private ArchiveImpact archiveImpact;

    @Column(name = "skipped_by", length = 64)
    private String skippedBy;

    @Column(name = "skipped_at")
    private LocalDateTime skippedAt;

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

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }

    public Integer getAggregateVersion() {
        return aggregateVersion;
    }

    public void setAggregateVersion(Integer aggregateVersion) {
        this.aggregateVersion = aggregateVersion;
    }

    public InboxStatus getStatus() {
        return status;
    }

    public void setStatus(InboxStatus status) {
        this.status = status;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Boolean getManualSkip() {
        return manualSkip;
    }

    public void setManualSkip(Boolean manualSkip) {
        this.manualSkip = manualSkip;
    }

    public String getSkipReason() {
        return skipReason;
    }

    public void setSkipReason(String skipReason) {
        this.skipReason = skipReason;
    }

    public ArchiveImpact getArchiveImpact() {
        return archiveImpact;
    }

    public void setArchiveImpact(ArchiveImpact archiveImpact) {
        this.archiveImpact = archiveImpact;
    }

    public String getSkippedBy() {
        return skippedBy;
    }

    public void setSkippedBy(String skippedBy) {
        this.skippedBy = skippedBy;
    }

    public LocalDateTime getSkippedAt() {
        return skippedAt;
    }

    public void setSkippedAt(LocalDateTime skippedAt) {
        this.skippedAt = skippedAt;
    }
}
