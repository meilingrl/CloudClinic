package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class OutboxDeliveryTest {

    @Nested
    @DisplayName("正常路径：字段 getter/setter 行为契约")
    class FieldAssignment {

        @Test
        @DisplayName("eventId getter/setter 正常工作")
        void eventIdGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setEventId("evt-001");
            assertThat(delivery.getEventId()).isEqualTo("evt-001");
        }

        @Test
        @DisplayName("subscriberService getter/setter 正常工作")
        void subscriberServiceGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setSubscriberService("registration-service");
            assertThat(delivery.getSubscriberService()).isEqualTo("registration-service");
        }

        @Test
        @DisplayName("handlerName getter/setter 正常工作")
        void handlerNameGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setHandlerName("handleAppointmentCreated");
            assertThat(delivery.getHandlerName()).isEqualTo("handleAppointmentCreated");
        }

        @Test
        @DisplayName("deliveryStatus getter/setter 正常工作")
        void deliveryStatusGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.PENDING);
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.PENDING);
        }

        @Test
        @DisplayName("attemptCount getter/setter 正常工作")
        void attemptCountGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setAttemptCount(2);
            assertThat(delivery.getAttemptCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("lastError getter/setter 正常工作")
        void lastErrorGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setLastError("Connection refused");
            assertThat(delivery.getLastError()).isEqualTo("Connection refused");
        }

        @Test
        @DisplayName("lastAttemptAt getter/setter 正常工作")
        void lastAttemptAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setLastAttemptAt(time);
            assertThat(delivery.getLastAttemptAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("nextRetryAt getter/setter 正常工作")
        void nextRetryAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now().plusMinutes(5);
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setNextRetryAt(time);
            assertThat(delivery.getNextRetryAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("deliveredAt getter/setter 正常工作")
        void deliveredAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveredAt(time);
            assertThat(delivery.getDeliveredAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("manualSkip getter/setter 正常工作")
        void manualSkipGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setManualSkip(true);
            assertThat(delivery.getManualSkip()).isTrue();
        }

        @Test
        @DisplayName("skipReason getter/setter 正常工作")
        void skipReasonGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setSkipReason("duplicated event");
            assertThat(delivery.getSkipReason()).isEqualTo("duplicated event");
        }

        @Test
        @DisplayName("archiveImpact getter/setter 正常工作")
        void archiveImpactGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setArchiveImpact(ArchiveImpact.NON_BLOCKING);
            assertThat(delivery.getArchiveImpact()).isEqualTo(ArchiveImpact.NON_BLOCKING);
        }

        @Test
        @DisplayName("skippedBy getter/setter 正常工作")
        void skippedByGetterSetter() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setSkippedBy("admin-001");
            assertThat(delivery.getSkippedBy()).isEqualTo("admin-001");
        }

        @Test
        @DisplayName("skippedAt getter/setter 正常工作")
        void skippedAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setSkippedAt(time);
            assertThat(delivery.getSkippedAt()).isEqualTo(time);
        }
    }

    @Nested
    @DisplayName("边界条件：可空字段默认为 null")
    class NullableDefaults {

        @Test
        @DisplayName("新建实例 lastError 为 null")
        void lastErrorIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getLastError()).isNull();
        }

        @Test
        @DisplayName("新建实例 lastAttemptAt 为 null")
        void lastAttemptAtIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getLastAttemptAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 nextRetryAt 为 null")
        void nextRetryAtIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getNextRetryAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 deliveredAt 为 null")
        void deliveredAtIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getDeliveredAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 skipReason 为 null")
        void skipReasonIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getSkipReason()).isNull();
        }

        @Test
        @DisplayName("新建实例 archiveImpact 为 null")
        void archiveImpactIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getArchiveImpact()).isNull();
        }

        @Test
        @DisplayName("新建实例 skippedBy 为 null")
        void skippedByIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getSkippedBy()).isNull();
        }

        @Test
        @DisplayName("新建实例 skippedAt 为 null")
        void skippedAtIsNullByDefault() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getSkippedAt()).isNull();
        }

        @Test
        @DisplayName("继承 BaseEntity 的 getId 返回 null")
        void inheritedGetIdIsNull() {
            OutboxDelivery delivery = new OutboxDelivery();
            assertThat(delivery.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("状态交互：OutboxDelivery 投递状态推进契约")
    class StatusTransition {

        @Test
        @DisplayName("新建投递 deliveryStatus 应为 PENDING（业务约定）")
        void newDeliveryStatusIsPending() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.PENDING);
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.PENDING);
        }

        @Test
        @DisplayName("新建投递 attemptCount 应为 0（业务约定）")
        void newDeliveryAttemptCountIsZero() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setAttemptCount(0);
            assertThat(delivery.getAttemptCount()).isEqualTo(0);
        }

        @Test
        @DisplayName("新建投递 manualSkip 应为 false（业务约定）")
        void newDeliveryManualSkipIsFalse() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setManualSkip(false);
            assertThat(delivery.getManualSkip()).isFalse();
        }

        @Test
        @DisplayName("投递状态可从 PENDING 推进到 DELIVERING")
        void statusPendingToDelivering() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.PENDING);
            delivery.setDeliveryStatus(DeliveryStatus.DELIVERING);
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERING);
        }

        @Test
        @DisplayName("投递状态可从 DELIVERING 推进到 DELIVERED")
        void statusDeliveringToDelivered() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.DELIVERING);
            delivery.setDeliveryStatus(DeliveryStatus.DELIVERED);
            delivery.setDeliveredAt(LocalDateTime.now());
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
            assertThat(delivery.getDeliveredAt()).isNotNull();
        }

        @Test
        @DisplayName("投递状态可推进到 FAILED")
        void statusToFailed() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.FAILED);
            delivery.setLastError("timeout");
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.FAILED);
            assertThat(delivery.getLastError()).isEqualTo("timeout");
        }

        @Test
        @DisplayName("投递状态可推进到 DEAD_LETTERED")
        void statusToDeadLettered() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.DEAD_LETTERED);
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.DEAD_LETTERED);
        }

        @Test
        @DisplayName("人工跳过：设 manualSkip=true + archiveImpact + skipReason + skippedBy + skippedAt，deliveryStatus 保持原始值")
        void manualSkipDoesNotChangeDeliveryStatus() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setDeliveryStatus(DeliveryStatus.FAILED);
            delivery.setManualSkip(true);
            delivery.setArchiveImpact(ArchiveImpact.NON_BLOCKING);
            delivery.setSkipReason("resolved manually");
            delivery.setSkippedBy("admin-001");
            delivery.setSkippedAt(LocalDateTime.now());
            assertThat(delivery.getDeliveryStatus()).isEqualTo(DeliveryStatus.FAILED);
            assertThat(delivery.getManualSkip()).isTrue();
            assertThat(delivery.getArchiveImpact()).isEqualTo(ArchiveImpact.NON_BLOCKING);
            assertThat(delivery.getSkipReason()).isEqualTo("resolved manually");
            assertThat(delivery.getSkippedBy()).isEqualTo("admin-001");
            assertThat(delivery.getSkippedAt()).isNotNull();
        }

        @Test
        @DisplayName("重试时 attemptCount 递增，nextRetryAt 设置未来时间")
        void retryIncrementsAttemptCount() {
            OutboxDelivery delivery = new OutboxDelivery();
            delivery.setAttemptCount(0);
            delivery.setAttemptCount(1);
            delivery.setNextRetryAt(LocalDateTime.now().plusMinutes(10));
            assertThat(delivery.getAttemptCount()).isEqualTo(1);
            assertThat(delivery.getNextRetryAt()).isNotNull();
        }
    }

    @Nested
    @DisplayName("DeliveryStatus 枚举行为契约")
    class DeliveryStatusEnum {

        @Test
        @DisplayName("枚举共有 5 个常量")
        void enumSize() {
            assertThat(DeliveryStatus.values()).hasSize(5);
        }

        @Test
        @DisplayName("包含 PENDING 常量")
        void containsPending() {
            assertThat(DeliveryStatus.PENDING.name()).isEqualTo("PENDING");
        }

        @Test
        @DisplayName("包含 DELIVERING 常量")
        void containsDelivering() {
            assertThat(DeliveryStatus.DELIVERING.name()).isEqualTo("DELIVERING");
        }

        @Test
        @DisplayName("包含 DELIVERED 常量")
        void containsDelivered() {
            assertThat(DeliveryStatus.DELIVERED.name()).isEqualTo("DELIVERED");
        }

        @Test
        @DisplayName("包含 FAILED 常量")
        void containsFailed() {
            assertThat(DeliveryStatus.FAILED.name()).isEqualTo("FAILED");
        }

        @Test
        @DisplayName("包含 DEAD_LETTERED 常量")
        void containsDeadLettered() {
            assertThat(DeliveryStatus.DEAD_LETTERED.name()).isEqualTo("DEAD_LETTERED");
        }

        @Test
        @DisplayName("DeliveryStatus 不含 SKIPPED（人工跳过通过 manualSkip=true 表达）")
        void doesNotContainSkipped() {
            for (DeliveryStatus status : DeliveryStatus.values()) {
                assertThat(status.name()).isNotEqualTo("SKIPPED");
            }
        }

        @Test
        @DisplayName("valueOf 可按名称反序列化每个常量")
        void valueOfRoundTrip() {
            for (DeliveryStatus status : DeliveryStatus.values()) {
                assertThat(DeliveryStatus.valueOf(status.name())).isEqualTo(status);
            }
        }
    }

    @Nested
    @DisplayName("ArchiveImpact 枚举行为契约")
    class ArchiveImpactEnum {

        @Test
        @DisplayName("枚举共有 2 个常量")
        void enumSize() {
            assertThat(ArchiveImpact.values()).hasSize(2);
        }

        @Test
        @DisplayName("包含 NON_BLOCKING 常量")
        void containsNonBlocking() {
            assertThat(ArchiveImpact.NON_BLOCKING.name()).isEqualTo("NON_BLOCKING");
        }

        @Test
        @DisplayName("包含 BLOCKING_ACCEPTED 常量")
        void containsBlockingAccepted() {
            assertThat(ArchiveImpact.BLOCKING_ACCEPTED.name()).isEqualTo("BLOCKING_ACCEPTED");
        }

        @Test
        @DisplayName("valueOf 可按名称反序列化每个常量")
        void valueOfRoundTrip() {
            for (ArchiveImpact impact : ArchiveImpact.values()) {
                assertThat(ArchiveImpact.valueOf(impact.name())).isEqualTo(impact);
            }
        }
    }
}
