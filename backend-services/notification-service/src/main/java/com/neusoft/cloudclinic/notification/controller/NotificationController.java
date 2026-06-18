package com.neusoft.cloudclinic.notification.controller;

import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.notification.application.NotificationApplicationService;
import com.neusoft.cloudclinic.notification.dto.CursorPullResponse;
import com.neusoft.cloudclinic.notification.dto.MarkReadRequest;
import com.neusoft.cloudclinic.notification.dto.NotificationResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationApplicationService notificationApplicationService;

    public NotificationController(NotificationApplicationService notificationApplicationService) {
        this.notificationApplicationService = notificationApplicationService;
    }

    @GetMapping
    public Result<List<NotificationResponse>> latest(@CurrentUser CurrentUserInfo currentUser,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(notificationApplicationService.latestForCurrentAccount(currentUser, size));
    }

    @GetMapping("/pull")
    public Result<CursorPullResponse> pull(@CurrentUser CurrentUserInfo currentUser,
            @RequestParam(defaultValue = "0") Long afterCursor,
            @RequestParam(defaultValue = "50") int size) {
        return Result.success(notificationApplicationService.pullForCurrentAccount(currentUser, afterCursor, size));
    }

    @PatchMapping("/read")
    public Result<List<NotificationResponse>> markRead(@CurrentUser CurrentUserInfo currentUser,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody MarkReadRequest request) {
        return Result.success(notificationApplicationService.markReadForCurrentAccount(currentUser,
                request.notificationIds(), idempotencyKey));
    }
}
