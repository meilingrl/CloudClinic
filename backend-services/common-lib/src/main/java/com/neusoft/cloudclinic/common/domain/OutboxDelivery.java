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
@Table(name = "outbox_delivery",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_outbox_delivery_event_subscriber_handler",
        columnNames = {"event_id", "subscriber_service", "handler_name"}
    ),
    indexes = {
        @Index(name = "idx_outbox_delivery_status", columnList = "delivery_status"),
        @Index(name = "idx_outbox_delivery_next_retry_at", columnList = "delivery_status, next_retry_at")
    }
)
public class OutboxDelivery extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "subscriber_service", nullable = false, length = 64)
    private String subscriberService;

    @Column(name = "handler_name", nullable = false, length = 128)
    private String handlerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 32)
    private DeliveryStatus deliveryStatus;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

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

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(DeliveryStatus deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public void setLastAttemptAt(LocalDateTime lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }

    public LocalDateTime getNextRetryAt() {
        return nextRetryAt;
    }

    public void setNextRetryAt(LocalDateTime nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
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
