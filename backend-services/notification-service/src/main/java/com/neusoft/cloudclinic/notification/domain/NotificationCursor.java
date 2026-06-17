package com.neusoft.cloudclinic.notification.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_cursor")
public class NotificationCursor extends BaseEntity {

    @Column(name = "account_id", nullable = false, unique = true)
    private Long accountId;

    @Column(name = "last_seen_notification_id", nullable = false)
    private Long lastSeenNotificationId;

    @Column(name = "updated_seen_at")
    private LocalDateTime updatedSeenAt;

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getLastSeenNotificationId() {
        return lastSeenNotificationId;
    }

    public void setLastSeenNotificationId(Long lastSeenNotificationId) {
        this.lastSeenNotificationId = lastSeenNotificationId;
    }

    public LocalDateTime getUpdatedSeenAt() {
        return updatedSeenAt;
    }

    public void setUpdatedSeenAt(LocalDateTime updatedSeenAt) {
        this.updatedSeenAt = updatedSeenAt;
    }
}
