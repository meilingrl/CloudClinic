package com.neusoft.cloudclinic.notification.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.notification.application.NotificationApplicationService;
import com.neusoft.cloudclinic.notification.dto.NotificationPublishResult;
import com.neusoft.cloudclinic.notification.dto.NotificationRequestedEventRequest;
import com.neusoft.cloudclinic.notification.security.ServiceTokenGuard;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/notifications")
public class InternalNotificationController {

    private final NotificationApplicationService notificationApplicationService;
    private final ServiceTokenGuard serviceTokenGuard;

    public InternalNotificationController(NotificationApplicationService notificationApplicationService,
            ServiceTokenGuard serviceTokenGuard) {
        this.notificationApplicationService = notificationApplicationService;
        this.serviceTokenGuard = serviceTokenGuard;
    }

    @PostMapping("/events/notification-requested")
    public Result<NotificationPublishResult> handleNotificationRequested(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            @RequestHeader(value = SecurityConstants.X_TRACE_ID, required = false) String traceId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody NotificationRequestedEventRequest request) {
        serviceTokenGuard.requireScope(authorization, "notification.publish", traceId);
        return Result.success(notificationApplicationService.handleNotificationRequested(request, idempotencyKey));
    }
}
