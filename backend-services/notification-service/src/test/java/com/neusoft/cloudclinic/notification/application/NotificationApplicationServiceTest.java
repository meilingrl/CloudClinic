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
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

class NotificationApplicationServiceTest {

    private final NotificationRecordRepository recordRepository = mock(NotificationRecordRepository.class);
    private final NotificationDeliveryRepository deliveryRepository = mock(NotificationDeliveryRepository.class);
    private final NotificationCursorRepository cursorRepository = mock(NotificationCursorRepository.class);
    private final NotificationSessionRegistry sessionRegistry = mock(NotificationSessionRegistry.class);
    private final NotificationApplicationService service = new NotificationApplicationService(
            recordRepository, deliveryRepository, cursorRepository, sessionRegistry);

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

        var result = service.handleNotificationRequested(request());

        assertThat(result.notificationId()).isEqualTo(42L);
        assertThat(result.created()).isTrue();
        assertThat(result.topics()).containsExactly("user:7", "role:DOCTOR", "department:3");
        assertThat(result.deliveredSessions()).isEqualTo(2);
        verify(sessionRegistry).push(eq(result.topics()), any());
        verify(deliveryRepository, times(3)).save(any(NotificationDelivery.class));
    }

    @Test
    void handleNotificationRequestedIsIdempotentByDeduplicationKey() {
        NotificationRecord existing = new NotificationRecord();
        ReflectionTestUtils.setField(existing, "id", 42L);
        when(recordRepository.findByDeduplicationKey("event:event-1")).thenReturn(Optional.of(existing));

        var result = service.handleNotificationRequested(request());

        assertThat(result.notificationId()).isEqualTo(42L);
        assertThat(result.created()).isFalse();
    }

    @Test
    void handleNotificationRequestedRequiresExactlyOneSource() {
        var bad = new NotificationRequestedEventRequest("event-1", "command-1", "billing-service",
                7L, null, null, null, "title", "content", "INFO", null, null, null);

        assertThatThrownBy(() -> service.handleNotificationRequested(bad))
                .isInstanceOf(BusinessException.class);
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

        var responses = service.markReadForCurrentAccount(currentUser(7L), List.of(42L));

        assertThat(responses).hasSize(1);
        assertThat(record.getStatus()).isEqualTo(NotificationStatus.READ);
        verify(cursorRepository).findByAccountId(7L);
    }

    private NotificationRequestedEventRequest request() {
        return new NotificationRequestedEventRequest("event-1", null, "billing-service",
                7L, "DOCTOR", 3L, null, "支付成功", "患者完成模拟支付", "INFO",
                "PAYMENT", "99", null);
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
}
