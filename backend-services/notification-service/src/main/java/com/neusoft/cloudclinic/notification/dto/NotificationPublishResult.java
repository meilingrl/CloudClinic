package com.neusoft.cloudclinic.notification.dto;

import java.util.List;

public record NotificationPublishResult(
        Long notificationId,
        boolean created,
        List<String> topics,
        int deliveredSessions) {
}
