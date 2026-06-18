package com.neusoft.cloudclinic.notification.application;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.notification.domain.NotificationCursor;
import com.neusoft.cloudclinic.notification.domain.NotificationDelivery;
import com.neusoft.cloudclinic.notification.domain.NotificationDeliveryStatus;
import com.neusoft.cloudclinic.notification.domain.NotificationRecord;
import com.neusoft.cloudclinic.notification.domain.NotificationSeverity;
import com.neusoft.cloudclinic.notification.domain.NotificationStatus;
import com.neusoft.cloudclinic.notification.dto.CursorPullResponse;
import com.neusoft.cloudclinic.notification.dto.NotificationPublishResult;
import com.neusoft.cloudclinic.notification.dto.NotificationRequestedEventRequest;
import com.neusoft.cloudclinic.notification.dto.NotificationResponse;
import com.neusoft.cloudclinic.notification.dto.NotificationWebSocketMessage;
import com.neusoft.cloudclinic.notification.repository.NotificationCursorRepository;
import com.neusoft.cloudclinic.notification.repository.NotificationDeliveryRepository;
import com.neusoft.cloudclinic.notification.repository.NotificationRecordRepository;
import com.neusoft.cloudclinic.notification.ws.NotificationSessionRegistry;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationApplicationService {

    private static final int MAX_PULL_SIZE = 100;

    private final NotificationRecordRepository recordRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final NotificationCursorRepository cursorRepository;
    private final NotificationSessionRegistry sessionRegistry;
    private final IdempotencyService idempotencyService;

    public NotificationApplicationService(NotificationRecordRepository recordRepository,
            NotificationDeliveryRepository deliveryRepository,
            NotificationCursorRepository cursorRepository,
            NotificationSessionRegistry sessionRegistry, IdempotencyService idempotencyService) {
        this.recordRepository = recordRepository;
        this.deliveryRepository = deliveryRepository;
        this.cursorRepository = cursorRepository;
        this.sessionRegistry = sessionRegistry;
        this.idempotencyService = idempotencyService;
    }

    @Transactional
    public NotificationPublishResult handleNotificationRequested(NotificationRequestedEventRequest request,
            String idempotencyKey) {
        return idempotencyService.execute(idempotencyKey, "NOTIFICATION_PUBLISH", publishBusinessKey(request),
                request, NotificationPublishResult.class, () -> doHandleNotificationRequested(request));
    }

    private NotificationPublishResult doHandleNotificationRequested(NotificationRequestedEventRequest request) {
        validateSourceContract(request);
        List<String> topics = resolveTopics(request);
        String deduplicationKey = resolveDeduplicationKey(request);
        return recordRepository.findByDeduplicationKey(deduplicationKey)
                .map(existing -> new NotificationPublishResult(existing.getId(), false, topics, 0))
                .orElseGet(() -> createAndPush(request, deduplicationKey, topics));
    }

    @Transactional(readOnly = true)
    public CursorPullResponse pullForCurrentAccount(CurrentUserInfo currentUser, Long afterCursor, int size) {
        return pull(requireAccountId(currentUser), afterCursor, size);
    }

    @Transactional(readOnly = true)
    public CursorPullResponse pull(Long accountId, Long afterCursor, int size) {
        int boundedSize = Math.max(1, Math.min(size, MAX_PULL_SIZE));
        List<NotificationRecord> records = recordRepository.findByRecipientAccountIdAndIdGreaterThanOrderByIdAsc(
                accountId, afterCursor == null ? 0L : afterCursor, PageRequest.of(0, boundedSize + 1));
        boolean hasMore = records.size() > boundedSize;
        List<NotificationRecord> page = hasMore ? records.subList(0, boundedSize) : records;
        Long nextCursor = page.isEmpty() ? (afterCursor == null ? 0L : afterCursor) : page.get(page.size() - 1).getId();
        return new CursorPullResponse(nextCursor, hasMore, page.stream().map(this::toResponse).toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> latestForCurrentAccount(CurrentUserInfo currentUser, int size) {
        return latest(requireAccountId(currentUser), size);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> latest(Long accountId, int size) {
        int boundedSize = Math.max(1, Math.min(size, MAX_PULL_SIZE));
        return recordRepository.findByRecipientAccountIdOrderByIdDesc(accountId, PageRequest.of(0, boundedSize))
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public List<NotificationResponse> markReadForCurrentAccount(CurrentUserInfo currentUser,
            List<Long> notificationIds, String idempotencyKey) {
        Long accountId = requireAccountId(currentUser);
        NotificationResponse[] responses = idempotencyService.execute(idempotencyKey, "NOTIFICATION_MARK_READ",
                "account:" + accountId, new MarkReadIdempotencyRequest(accountId, notificationIds),
                NotificationResponse[].class, () -> markRead(accountId, notificationIds).toArray(NotificationResponse[]::new));
        return Arrays.asList(responses);
    }

    @Transactional
    public List<NotificationResponse> markRead(Long accountId, List<Long> notificationIds) {
        List<NotificationResponse> responses = new ArrayList<>();
        Long maxSeen = 0L;
        for (Long notificationId : notificationIds) {
            NotificationRecord record = recordRepository.findById(notificationId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
            if (!accountId.equals(record.getRecipientAccountId())) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            if (record.getStatus() != NotificationStatus.READ) {
                record.setStatus(NotificationStatus.READ);
                record.setReadAt(LocalDateTime.now());
            }
            maxSeen = Math.max(maxSeen, record.getId());
            responses.add(toResponse(record));
        }
        if (maxSeen > 0) {
            upsertCursor(accountId, maxSeen);
        }
        return responses;
    }

    private Long requireAccountId(CurrentUserInfo currentUser) {
        if (currentUser == null || currentUser.getAccountId() == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        return currentUser.getAccountId();
    }

    private NotificationPublishResult createAndPush(NotificationRequestedEventRequest request,
            String deduplicationKey, List<String> topics) {
        NotificationRecord record = new NotificationRecord();
        record.setDeduplicationKey(deduplicationKey);
        record.setSourceEventId(blankToNull(request.sourceEventId()));
        record.setSourceEventType(blankToNull(request.sourceEventType()));
        record.setSourceCommandId(blankToNull(request.sourceCommandId()));
        record.setSourceActionId(blankToNull(request.sourceActionId()));
        record.setSourceService(request.sourceService());
        record.setNotificationType(resolveNotificationType(request));
        record.setRecipientAccountId(request.recipientAccountId());
        record.setRecipientRole(blankToNull(request.recipientRole()));
        record.setRecipientDepartmentId(request.recipientDepartmentId());
        record.setVisitCaseId(request.visitCaseId());
        record.setPrimaryTopic(topics.get(0));
        record.setTitle(request.title());
        record.setContent(request.content());
        record.setSeverity(parseSeverity(request.severity()));
        record.setBusinessType(blankToNull(request.businessType()));
        record.setBusinessId(blankToNull(request.businessId()));
        record.setStatus(NotificationStatus.UNREAD);
        recordRepository.save(record);

        topics.forEach(topic -> saveDelivery(record.getId(), topic));
        NotificationResponse response = toResponse(record, topics);
        int delivered = sessionRegistry.push(topics, new NotificationWebSocketMessage(
                "NOTIFICATION", response, topics));
        return new NotificationPublishResult(record.getId(), true, topics, delivered);
    }

    private void saveDelivery(Long notificationId, String topic) {
        NotificationDelivery delivery = new NotificationDelivery();
        delivery.setNotificationId(notificationId);
        delivery.setTopic(topic);
        delivery.setStatus(NotificationDeliveryStatus.STORED);
        deliveryRepository.save(delivery);
    }

    private List<String> resolveTopics(NotificationRequestedEventRequest request) {
        Set<String> topics = new LinkedHashSet<>();
        if (request.recipientAccountId() != null) {
            topics.add("user:" + request.recipientAccountId());
        }
        if (request.recipientRole() != null && !request.recipientRole().isBlank()) {
            topics.add("role:" + request.recipientRole().trim());
        }
        if (request.recipientDepartmentId() != null) {
            topics.add("department:" + request.recipientDepartmentId());
        }
        if (request.visitCaseId() != null) {
            topics.add("visit:" + request.visitCaseId());
        }
        if (topics.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "notification target is required");
        }
        return List.copyOf(topics);
    }

    private void validateSourceContract(NotificationRequestedEventRequest request) {
        boolean hasEventId = hasText(request.sourceEventId());
        boolean hasEventType = hasText(request.sourceEventType());
        boolean hasCommand = hasText(request.sourceCommandId());
        boolean hasAction = hasText(request.sourceActionId());
        boolean hasEventGroup = hasEventId || hasEventType;
        boolean hasActionGroup = hasCommand || hasAction;
        if (hasEventGroup == hasActionGroup) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED,
                    "exactly one source group is required");
        }
        if (hasEventGroup && (!hasEventId || !hasEventType)) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED,
                    "sourceEventId, sourceEventType and sourceService are required for event source");
        }
        if (hasActionGroup && hasCommand == hasAction) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED,
                    "exactly one of sourceCommandId or sourceActionId is required for action source");
        }
        validateTrustedSource(request);
    }

    private void validateTrustedSource(NotificationRequestedEventRequest request) {
        String notificationType = resolveNotificationType(request);
        if ("AI_HIGH_RISK".equals(notificationType)
                && (!"ai-service".equals(normalizeText(request.sourceService()))
                || !"AiHighRiskDetectedEvent".equals(normalizeText(request.sourceEventType()))
                || !hasText(request.sourceEventId())
                || hasText(request.sourceCommandId())
                || hasText(request.sourceActionId()))) {
            throw new BusinessException(ErrorCode.FORBIDDEN,
                    "AI_HIGH_RISK notifications must come from ai-service AiHighRiskDetectedEvent");
        }
    }

    private String resolveDeduplicationKey(NotificationRequestedEventRequest request) {
        if (request.deduplicationKey() != null && !request.deduplicationKey().isBlank()) {
            return request.deduplicationKey().trim();
        }
        return request.sourceEventId() != null && !request.sourceEventId().isBlank()
                ? "event:" + request.sourceEventId().trim()
                : actionSourcePrefix(request) + actionSourceId(request);
    }

    private String publishBusinessKey(NotificationRequestedEventRequest request) {
        if (hasText(request.deduplicationKey())) {
            return "dedup:" + request.deduplicationKey().trim();
        }
        if (hasText(request.sourceEventId())) {
            return "event:" + request.sourceEventId().trim();
        }
        return actionSourcePrefix(request) + actionSourceId(request);
    }

    private String actionSourcePrefix(NotificationRequestedEventRequest request) {
        return hasText(request.sourceCommandId()) ? "command:" : "action:";
    }

    private String actionSourceId(NotificationRequestedEventRequest request) {
        return hasText(request.sourceCommandId())
                ? request.sourceCommandId().trim()
                : request.sourceActionId().trim();
    }

    private String resolveNotificationType(NotificationRequestedEventRequest request) {
        String explicit = normalizeText(request.notificationType());
        if (explicit != null) {
            return explicit.toUpperCase(Locale.ROOT);
        }
        String businessType = normalizeText(request.businessType());
        return businessType == null ? "GENERAL" : businessType.toUpperCase(Locale.ROOT);
    }

    private void upsertCursor(Long accountId, Long maxSeen) {
        NotificationCursor cursor = cursorRepository.findByAccountId(accountId).orElseGet(() -> {
            NotificationCursor newCursor = new NotificationCursor();
            newCursor.setAccountId(accountId);
            newCursor.setLastSeenNotificationId(0L);
            return newCursor;
        });
        if (cursor.getLastSeenNotificationId() < maxSeen) {
            cursor.setLastSeenNotificationId(maxSeen);
            cursor.setUpdatedSeenAt(LocalDateTime.now());
            cursorRepository.save(cursor);
        }
    }

    private NotificationSeverity parseSeverity(String severity) {
        try {
            return NotificationSeverity.valueOf(severity.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "unsupported notification severity");
        }
    }

    private NotificationResponse toResponse(NotificationRecord record) {
        return toResponse(record, List.of(record.getPrimaryTopic()));
    }

    private NotificationResponse toResponse(NotificationRecord record, List<String> topics) {
        return new NotificationResponse(record.getId(), record.getId(), record.getTitle(), record.getContent(),
                record.getSeverity(), record.getStatus(), record.getBusinessType(), record.getBusinessId(),
                record.getPrimaryTopic(), topics, record.getReadAt(), record.getCreatedAt(), record.getVersion());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeText(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private record MarkReadIdempotencyRequest(Long accountId, List<Long> notificationIds) {
    }
}
