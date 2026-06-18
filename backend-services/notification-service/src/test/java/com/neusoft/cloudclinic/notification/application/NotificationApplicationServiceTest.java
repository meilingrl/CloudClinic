package com.neusoft.cloudclinic.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.notification.domain.NotificationDelivery;
import com.neusoft.cloudclinic.notification.domain.NotificationRecord;
import com.neusoft.cloudclinic.notification.domain.NotificationSeverity;
import com.neusoft.cloudclinic.notification.domain.NotificationStatus;
import com.neusoft.cloudclinic.notification.dto.CursorPullResponse;
import com.neusoft.cloudclinic.notification.dto.NotificationRequestedEventRequest;
import com.neusoft.cloudclinic.notification.repository.NotificationCursorRepository;
import com.neusoft.cloudclinic.notification.repository.NotificationDeliveryRepository;
import com.neusoft.cloudclinic.notification.repository.NotificationRecordRepository;
import com.neusoft.cloudclinic.notification.ws.NotificationSessionRegistry;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

class NotificationApplicationServiceTest {

    private final NotificationRecordRepository recordRepository = mock(NotificationRecordRepository.class);
    private final NotificationDeliveryRepository deliveryRepository = mock(NotificationDeliveryRepository.class);
    private final NotificationCursorRepository cursorRepository = mock(NotificationCursorRepository.class);
    private final NotificationSessionRegistry sessionRegistry = mock(NotificationSessionRegistry.class);
    private final IdempotencyService idempotencyService = mock(IdempotencyService.class);
    private final NotificationApplicationService service = new NotificationApplicationService(
            recordRepository, deliveryRepository, cursorRepository, sessionRegistry, idempotencyService);

    @Test
    void handleNotificationRequestedStoresAndPushesTopics() {
        when(recordRepository.findByDeduplicationKey("event:event-1")).thenReturn(Optional.empty());
        when(recordRepository.save(any(NotificationRecord.class))).thenAnswer(invocation -> {
            NotificationRecord record = invocation.getArgument(0);
            ReflectionTestUtils.setField(record, "id", 42L);
            return record;
        });
        when(deliveryRepository.save(any(NotificationDelivery.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sessionRegistry.push(any(), any())).thenReturn(2);
        stubIdempotency();

        var result = service.handleNotificationRequested(request(), "notification-publish-1");

        assertThat(result.notificationId()).isEqualTo(42L);
        assertThat(result.created()).isTrue();
        assertThat(result.topics()).containsExactly("user:7", "role:DOCTOR", "department:3");
        assertThat(result.deliveredSessions()).isEqualTo(2);
        verify(recordRepository).save(org.mockito.ArgumentMatchers.argThat(record ->
                "PaymentSucceededEvent".equals(record.getSourceEventType())
                        && "PAYMENT".equals(record.getNotificationType())));
        verify(sessionRegistry).push(eq(result.topics()), any());
        verify(deliveryRepository, times(3)).save(any(NotificationDelivery.class));
    }

    @Test
    void handleNotificationRequestedIsIdempotentByDeduplicationKey() {
        NotificationRecord existing = new NotificationRecord();
        ReflectionTestUtils.setField(existing, "id", 42L);
        when(recordRepository.findByDeduplicationKey("event:event-1")).thenReturn(Optional.of(existing));
        stubIdempotency();

        var result = service.handleNotificationRequested(request(), "notification-publish-2");

        assertThat(result.notificationId()).isEqualTo(42L);
        assertThat(result.created()).isFalse();
    }

    @Test
    void handleNotificationRequestedRequiresExactlyOneSource() {
        var bad = new NotificationRequestedEventRequest("event-1", "PaymentSucceededEvent",
                "command-1", null, "billing-service", null, 7L, null, null, null,
                "title", "content", "INFO", null, null, null);

        stubIdempotency();

        assertThatThrownBy(() -> service.handleNotificationRequested(bad, "notification-publish-bad-1"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED));
    }

    @Test
    void handleNotificationRequestedRequiresCompleteEventSourceGroup() {
        var bad = new NotificationRequestedEventRequest("event-1", null, null, null,
                "billing-service", null, 7L, null, null, null,
                "title", "content", "INFO", null, null, null);

        stubIdempotency();

        assertThatThrownBy(() -> service.handleNotificationRequested(bad, "notification-publish-bad-2"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED));
    }

    @Test
    void handleNotificationRequestedRejectsActionSourceWithBothCommandAndActionId() {
        var bad = new NotificationRequestedEventRequest(null, null, "command-1", "manual-close-1",
                "billing-service", null, 7L, null, null, null,
                "title", "content", "INFO", null, null, null);

        stubIdempotency();

        assertThatThrownBy(() -> service.handleNotificationRequested(bad, "notification-publish-bad-3"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED));
    }

    @Test
    void handleNotificationRequestedRejectsAiHighRiskFromUntrustedSource() {
        var bad = new NotificationRequestedEventRequest("event-1", "ManualNotificationRequestedEvent",
                null, null, "billing-service", "AI_HIGH_RISK", 7L, null, null, null,
                "AI 高风险", "高风险处方", "CRITICAL", "AI", "risk-1", null);

        stubIdempotency();

        assertThatThrownBy(() -> service.handleNotificationRequested(bad, "notification-publish-bad-4"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.FORBIDDEN));
    }

    @Test
    void handleNotificationRequestedAllowsAiHighRiskFromTrustedAiEvent() {
        when(recordRepository.findByDeduplicationKey("event:ai-risk-1")).thenReturn(Optional.empty());
        when(recordRepository.save(any(NotificationRecord.class))).thenAnswer(invocation -> {
            NotificationRecord record = invocation.getArgument(0);
            ReflectionTestUtils.setField(record, "id", 99L);
            return record;
        });
        var request = new NotificationRequestedEventRequest("ai-risk-1", "AiHighRiskDetectedEvent",
                null, null, "ai-service", "AI_HIGH_RISK", 7L, null, null, null,
                "AI 高风险", "处方存在高风险", "CRITICAL", "AI", "risk-1", null);
        stubIdempotency();

        var result = service.handleNotificationRequested(request, "notification-publish-ai-risk");

        assertThat(result.notificationId()).isEqualTo(99L);
        verify(recordRepository).save(org.mockito.ArgumentMatchers.argThat(record ->
                "AI_HIGH_RISK".equals(record.getNotificationType())
                        && "AiHighRiskDetectedEvent".equals(record.getSourceEventType())
                        && "ai-service".equals(record.getSourceService())));
    }

    @Test
    void markReadRejectsOtherAccountNotification() {
        NotificationRecord record = new NotificationRecord();
        record.setRecipientAccountId(8L);
        record.setStatus(NotificationStatus.UNREAD);
        record.setSeverity(NotificationSeverity.INFO);
        when(recordRepository.findById(42L)).thenReturn(Optional.of(record));

        assertThatThrownBy(() -> service.markRead(7L, java.util.List.of(42L)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void pullForCurrentAccountUsesJwtAccountIdAndIgnoresClientAccountFacts() {
        NotificationRecord record = notification(42L, 7L);
        when(recordRepository.findByRecipientAccountIdAndIdGreaterThanOrderByIdAsc(eq(7L), eq(0L), any(Pageable.class)))
                .thenReturn(List.of(record));

        CursorPullResponse response = service.pullForCurrentAccount(currentUser(7L), 0L, 50);

        assertThat(response.notifications()).hasSize(1);
        assertThat(response.notifications().get(0).notificationId()).isEqualTo(42L);
        verify(recordRepository).findByRecipientAccountIdAndIdGreaterThanOrderByIdAsc(eq(7L), eq(0L),
                any(Pageable.class));
    }

    @Test
    void latestForCurrentAccountRequiresAccountIdBeforeRepositoryLookup() {
        assertThatThrownBy(() -> service.latestForCurrentAccount(currentUser(null), 20))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_REQUIRED));
    }

    @Test
    void markReadForCurrentAccountUsesJwtAccountId() {
        NotificationRecord record = notification(42L, 7L);
        when(recordRepository.findById(42L)).thenReturn(Optional.of(record));
        when(cursorRepository.findByAccountId(7L)).thenReturn(Optional.empty());
        stubIdempotency();

        var responses = service.markReadForCurrentAccount(currentUser(7L), List.of(42L), "notification-read-1");

        assertThat(responses).hasSize(1);
        assertThat(record.getStatus()).isEqualTo(NotificationStatus.READ);
        verify(cursorRepository).findByAccountId(7L);
    }

    private NotificationRequestedEventRequest request() {
        return new NotificationRequestedEventRequest("event-1", "PaymentSucceededEvent", null, null,
                "billing-service", null, 7L, "DOCTOR", 3L, null, "支付成功",
                "患者完成模拟支付", "INFO", "PAYMENT", "99", null);
    }

    private CurrentUserInfo currentUser(Long accountId) {
        return new CurrentUserInfo(accountId, "PATIENT", Set.of("PATIENT"), 70L, null, null, null,
                "default", 0L, 0L);
    }

    private NotificationRecord notification(Long id, Long accountId) {
        NotificationRecord record = new NotificationRecord();
        ReflectionTestUtils.setField(record, "id", id);
        record.setRecipientAccountId(accountId);
        record.setPrimaryTopic("user:" + accountId);
        record.setTitle("title");
        record.setContent("content");
        record.setSeverity(NotificationSeverity.INFO);
        record.setStatus(NotificationStatus.UNREAD);
        return record;
    }

    @SuppressWarnings("unchecked")
    private void stubIdempotency() {
        when(idempotencyService.execute(any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> ((Supplier<Object>) invocation.getArgument(5)).get());
    }
}
