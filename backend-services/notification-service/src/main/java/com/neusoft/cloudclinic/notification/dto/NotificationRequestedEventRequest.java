package com.neusoft.cloudclinic.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotificationRequestedEventRequest(
        @Size(max = 64) String sourceEventId,
        @Size(max = 64) String sourceCommandId,
        @NotBlank @Size(max = 64) String sourceService,
        Long recipientAccountId,
        @Size(max = 64) String recipientRole,
        Long recipientDepartmentId,
        Long visitCaseId,
        @NotBlank @Size(max = 128) String title,
        @NotBlank @Size(max = 1024) String content,
        @NotBlank @Size(max = 32) String severity,
        @Size(max = 64) String businessType,
        @Size(max = 64) String businessId,
        @Size(max = 128) String deduplicationKey) {
}
