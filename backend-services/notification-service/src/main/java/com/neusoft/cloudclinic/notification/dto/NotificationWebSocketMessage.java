package com.neusoft.cloudclinic.notification.dto;

import java.util.List;

public record NotificationWebSocketMessage(
        String type,
        NotificationResponse notification,
        List<String> topics) {
}
