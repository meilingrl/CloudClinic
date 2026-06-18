package com.neusoft.cloudclinic.notification.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_record", indexes = {
        @Index(name = "idx_notification_recipient_cursor", columnList = "recipient_account_id, id"),
        @Index(name = "idx_notification_status", columnList = "recipient_account_id, status"),
        @Index(name = "idx_notification_dedup", columnList = "deduplication_key")
})
public class NotificationRecord extends BaseEntity {

    @Column(name = "deduplication_key", nullable = false, unique = true, length = 128)
    private String deduplicationKey;

    @Column(name = "source_event_id", length = 64)
    private String sourceEventId;

    @Column(name = "source_event_type", length = 128)
    private String sourceEventType;

    @Column(name = "source_command_id", length = 64)
    private String sourceCommandId;

    @Column(name = "source_action_id", length = 128)
    private String sourceActionId;

    @Column(name = "source_service", nullable = false, length = 64)
    private String sourceService;

    @Column(name = "notification_type", nullable = false, length = 64)
    private String notificationType;

    @Column(name = "recipient_account_id")
    private Long recipientAccountId;

    @Column(name = "recipient_role", length = 64)
    private String recipientRole;

    @Column(name = "recipient_department_id")
    private Long recipientDepartmentId;

    @Column(name = "visit_case_id")
    private Long visitCaseId;

    @Column(name = "primary_topic", nullable = false, length = 128)
    private String primaryTopic;

    @Column(name = "title", nullable = false, length = 128)
    private String title;

    @Column(name = "content", nullable = false, length = 1024)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 32)
    private NotificationSeverity severity;

    @Column(name = "business_type", length = 64)
    private String businessType;

    @Column(name = "business_id", length = 64)
    private String businessId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private NotificationStatus status;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    public String getDeduplicationKey() {
        return deduplicationKey;
    }

    public void setDeduplicationKey(String deduplicationKey) {
        this.deduplicationKey = deduplicationKey;
    }

    public String getSourceEventId() {
        return sourceEventId;
    }

    public void setSourceEventId(String sourceEventId) {
        this.sourceEventId = sourceEventId;
    }

    public String getSourceEventType() {
        return sourceEventType;
    }

    public void setSourceEventType(String sourceEventType) {
        this.sourceEventType = sourceEventType;
    }

    public String getSourceCommandId() {
        return sourceCommandId;
    }

    public void setSourceCommandId(String sourceCommandId) {
        this.sourceCommandId = sourceCommandId;
    }

    public String getSourceActionId() {
        return sourceActionId;
    }

    public void setSourceActionId(String sourceActionId) {
        this.sourceActionId = sourceActionId;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public Long getRecipientAccountId() {
        return recipientAccountId;
    }

    public void setRecipientAccountId(Long recipientAccountId) {
        this.recipientAccountId = recipientAccountId;
    }

    public String getRecipientRole() {
        return recipientRole;
    }

    public void setRecipientRole(String recipientRole) {
        this.recipientRole = recipientRole;
    }

    public Long getRecipientDepartmentId() {
        return recipientDepartmentId;
    }

    public void setRecipientDepartmentId(Long recipientDepartmentId) {
        this.recipientDepartmentId = recipientDepartmentId;
    }

    public Long getVisitCaseId() {
        return visitCaseId;
    }

    public void setVisitCaseId(Long visitCaseId) {
        this.visitCaseId = visitCaseId;
    }

    public String getPrimaryTopic() {
        return primaryTopic;
    }

    public void setPrimaryTopic(String primaryTopic) {
        this.primaryTopic = primaryTopic;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public NotificationSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(NotificationSeverity severity) {
        this.severity = severity;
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

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }
}
