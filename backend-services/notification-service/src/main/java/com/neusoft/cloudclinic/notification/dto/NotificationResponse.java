package com.neusoft.cloudclinic.notification.dto;

import com.neusoft.cloudclinic.notification.domain.NotificationSeverity;
import com.neusoft.cloudclinic.notification.domain.NotificationStatus;
import java.time.LocalDateTime;
import java.util.List;

public record NotificationResponse(
        Long notificationId,
        Long cursor,
        String title,
        String content,
        NotificationSeverity severity,
        NotificationStatus status,
        String businessType,
        String businessId,
        String primaryTopic,
        List<String> topics,
        LocalDateTime readAt,
        LocalDateTime createdAt,
        Long version) {
}
