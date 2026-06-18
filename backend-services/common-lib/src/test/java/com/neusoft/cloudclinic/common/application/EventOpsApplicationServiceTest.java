package com.neusoft.cloudclinic.common.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.neusoft.cloudclinic.common.domain.ArchiveImpact;
import com.neusoft.cloudclinic.common.domain.DeliveryStatus;
import com.neusoft.cloudclinic.common.domain.InboxEvent;
import com.neusoft.cloudclinic.common.domain.InboxStatus;
import com.neusoft.cloudclinic.common.domain.OutboxDelivery;
import com.neusoft.cloudclinic.common.dto.OpsEventCommandRequest;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.common.repository.OutboxDeliveryRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EventOpsApplicationServiceTest {

    private final OutboxEventRepository outboxEventRepository = mock(OutboxEventRepository.class);
    private final InboxEventRepository inboxEventRepository = mock(InboxEventRepository.class);
    private final OutboxDeliveryRepository outboxDeliveryRepository = mock(OutboxDeliveryRepository.class);
    private final EventOpsApplicationService service = new EventOpsApplicationService(outboxEventRepository,
            inboxEventRepository, outboxDeliveryRepository);

    @Test
    void listInboxPreservesHandlerLevelEventIdentity() {
        InboxEvent first = inbox(1L, "evt-1", "handler.a", InboxStatus.PROCESSED);
        InboxEvent second = inbox(2L, "evt-1", "handler.b", InboxStatus.PROCESSED);
        when(inboxEventRepository.findAll()).thenReturn(List.of(first, second));

        var records = service.list("inbox");

        assertThat(records).hasSize(2);
        assertThat(records).extracting("eventId").containsExactly("evt-1", "evt-1");
        assertThat(records).extracting("handlerName").containsExactly("handler.a", "handler.b");
    }

    @Test
    void replayInboxResetsOnlyRequestedHandlerRecord() {
        InboxEvent inbox = inbox(7L, "evt-7", "handler.a", InboxStatus.DEAD_LETTERED);
        inbox.setRetryCount(3);
        inbox.setManualSkip(true);
        when(inboxEventRepository.findById(7L)).thenReturn(Optional.of(inbox));

        var response = service.replay("inbox", 7L, command(null, "handler.a"));

        assertThat(response.status()).isEqualTo("RECEIVED");
        assertThat(inbox.getRetryCount()).isZero();
        assertThat(inbox.getManualSkip()).isFalse();
    }

    @Test
    void skipInboxStoresArchiveImpactAndSkipReason() {
        InboxEvent inbox = inbox(8L, "evt-8", "handler.a", InboxStatus.DEAD_LETTERED);
        when(inboxEventRepository.findById(8L)).thenReturn(Optional.of(inbox));

        var response = service.skip("inbox", 8L, new OpsEventCommandRequest("medical-record-service",
                "manual accept", "ops-user", "tenant-a", null, "handler.a", ArchiveImpact.BLOCKING_ACCEPTED,
                "known duplicate"));

        assertThat(response.status()).isEqualTo("SKIPPED_OLD_VERSION");
        assertThat(inbox.getManualSkip()).isTrue();
        assertThat(inbox.getSkipReason()).isEqualTo("known duplicate");
        assertThat(inbox.getArchiveImpact()).isEqualTo(ArchiveImpact.BLOCKING_ACCEPTED);
    }

    @Test
    void skipOutboxRequiresSubscriberAndHandler() {
        assertThatThrownBy(() -> service.skip("outbox", 9L, command(null, "handler.a")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void skipOutboxDeliveryUsesHandlerLevelKey() {
        OutboxDelivery delivery = new OutboxDelivery();
        delivery.setEventId("evt-10");
        delivery.setSubscriberService("notification-service");
        delivery.setHandlerName("notification.high-risk");
        delivery.setDeliveryStatus(DeliveryStatus.DEAD_LETTERED);
        delivery.setAttemptCount(5);
        delivery.setManualSkip(false);
        when(outboxDeliveryRepository.findById(10L)).thenReturn(Optional.of(delivery));

        var response = service.skip("outbox", 10L, new OpsEventCommandRequest("ai-service", "skip",
                "ops-user", "tenant-a", "notification-service", "notification.high-risk",
                ArchiveImpact.NON_BLOCKING, "expired notification"));

        assertThat(response.recordKind()).isEqualTo("OUTBOX_DELIVERY");
        assertThat(response.status()).isEqualTo("DELIVERED");
        assertThat(delivery.getManualSkip()).isTrue();
        assertThat(delivery.getSkipReason()).isEqualTo("expired notification");
    }

    private OpsEventCommandRequest command(String subscriberService, String handlerName) {
        return new OpsEventCommandRequest("medical-record-service", "retry", "ops-user", "tenant-a",
                subscriberService, handlerName, null, null);
    }

    private InboxEvent inbox(Long id, String eventId, String handlerName, InboxStatus status) {
        InboxEvent inbox = new InboxEvent();
        inbox.setEventId(eventId);
        inbox.setEventType("TestEvent");
        inbox.setHandlerName(handlerName);
        inbox.setSourceService("source-service");
        inbox.setAggregateId("1");
        inbox.setAggregateVersion(1);
        inbox.setStatus(status);
        inbox.setRetryCount(0);
        inbox.setManualSkip(false);
        return inbox;
    }
}
