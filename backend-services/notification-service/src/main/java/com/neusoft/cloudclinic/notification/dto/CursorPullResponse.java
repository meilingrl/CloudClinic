package com.neusoft.cloudclinic.notification.dto;

import java.util.List;

public record CursorPullResponse(
        Long nextCursor,
        boolean hasMore,
        List<NotificationResponse> notifications) {
}
