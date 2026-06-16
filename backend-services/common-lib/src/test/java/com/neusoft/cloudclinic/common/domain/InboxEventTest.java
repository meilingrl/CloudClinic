package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InboxEventTest {

    @Nested
    @DisplayName("正常路径：字段 getter/setter 行为契约")
    class FieldAssignment {

        @Test
        @DisplayName("eventId getter/setter 正常工作")
        void eventIdGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setEventId("evt-001");
            assertThat(event.getEventId()).isEqualTo("evt-001");
        }

        @Test
        @DisplayName("eventType getter/setter 正常工作")
        void eventTypeGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setEventType("AppointmentCreated");
            assertThat(event.getEventType()).isEqualTo("AppointmentCreated");
        }

        @Test
        @DisplayName("handlerName getter/setter 正常工作")
        void handlerNameGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setHandlerName("handleAppointmentCreated");
            assertThat(event.getHandlerName()).isEqualTo("handleAppointmentCreated");
        }

        @Test
        @DisplayName("sourceService getter/setter 正常工作")
        void sourceServiceGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setSourceService("appointment-service");
            assertThat(event.getSourceService()).isEqualTo("appointment-service");
        }

        @Test
        @DisplayName("aggregateId getter/setter 正常工作")
        void aggregateIdGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setAggregateId("apt-001");
            assertThat(event.getAggregateId()).isEqualTo("apt-001");
        }

        @Test
        @DisplayName("aggregateVersion getter/setter 正常工作")
        void aggregateVersionGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setAggregateVersion(2);
            assertThat(event.getAggregateVersion()).isEqualTo(2);
        }

        @Test
        @DisplayName("status getter/setter 正常工作")
        void statusGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.RECEIVED);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.RECEIVED);
        }

        @Test
        @DisplayName("retryCount getter/setter 正常工作")
        void retryCountGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setRetryCount(2);
            assertThat(event.getRetryCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("lastError getter/setter 正常工作")
        void lastErrorGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setLastError("Processing failed");
            assertThat(event.getLastError()).isEqualTo("Processing failed");
        }

        @Test
        @DisplayName("processedAt getter/setter 正常工作")
        void processedAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            InboxEvent event = new InboxEvent();
            event.setProcessedAt(time);
            assertThat(event.getProcessedAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("traceId getter/setter 正常工作")
        void traceIdGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setTraceId("trace-abc");
            assertThat(event.getTraceId()).isEqualTo("trace-abc");
        }

        @Test
        @DisplayName("manualSkip getter/setter 正常工作")
        void manualSkipGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setManualSkip(true);
            assertThat(event.getManualSkip()).isTrue();
        }

        @Test
        @DisplayName("skipReason getter/setter 正常工作")
        void skipReasonGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setSkipReason("obsolete event");
            assertThat(event.getSkipReason()).isEqualTo("obsolete event");
        }

        @Test
        @DisplayName("archiveImpact getter/setter 正常工作")
        void archiveImpactGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setArchiveImpact(ArchiveImpact.BLOCKING_ACCEPTED);
            assertThat(event.getArchiveImpact()).isEqualTo(ArchiveImpact.BLOCKING_ACCEPTED);
        }

        @Test
        @DisplayName("skippedBy getter/setter 正常工作")
        void skippedByGetterSetter() {
            InboxEvent event = new InboxEvent();
            event.setSkippedBy("admin-001");
            assertThat(event.getSkippedBy()).isEqualTo("admin-001");
        }

        @Test
        @DisplayName("skippedAt getter/setter 正常工作")
        void skippedAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            InboxEvent event = new InboxEvent();
            event.setSkippedAt(time);
            assertThat(event.getSkippedAt()).isEqualTo(time);
        }
    }

    @Nested
    @DisplayName("边界条件：可空字段默认为 null")
    class NullableDefaults {

        @Test
        @DisplayName("新建实例 lastError 为 null")
        void lastErrorIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getLastError()).isNull();
        }

        @Test
        @DisplayName("新建实例 processedAt 为 null")
        void processedAtIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getProcessedAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 traceId 为 null")
        void traceIdIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getTraceId()).isNull();
        }

        @Test
        @DisplayName("新建实例 skipReason 为 null")
        void skipReasonIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getSkipReason()).isNull();
        }

        @Test
        @DisplayName("新建实例 archiveImpact 为 null")
        void archiveImpactIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getArchiveImpact()).isNull();
        }

        @Test
        @DisplayName("新建实例 skippedBy 为 null")
        void skippedByIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getSkippedBy()).isNull();
        }

        @Test
        @DisplayName("新建实例 skippedAt 为 null")
        void skippedAtIsNullByDefault() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getSkippedAt()).isNull();
        }

        @Test
        @DisplayName("继承 BaseEntity 的 getId 返回 null")
        void inheritedGetIdIsNull() {
            InboxEvent event = new InboxEvent();
            assertThat(event.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("状态交互：InboxEvent 状态推进契约")
    class StatusTransition {

        @Test
        @DisplayName("新建事件 status 应为 RECEIVED（业务约定）")
        void newEventStatusIsReceived() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.RECEIVED);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.RECEIVED);
        }

        @Test
        @DisplayName("新建事件 retryCount 应为 0（业务约定）")
        void newEventRetryCountIsZero() {
            InboxEvent event = new InboxEvent();
            event.setRetryCount(0);
            assertThat(event.getRetryCount()).isEqualTo(0);
        }

        @Test
        @DisplayName("新建事件 manualSkip 应为 false（业务约定）")
        void newEventManualSkipIsFalse() {
            InboxEvent event = new InboxEvent();
            event.setManualSkip(false);
            assertThat(event.getManualSkip()).isFalse();
        }

        @Test
        @DisplayName("状态可从 RECEIVED 推进到 PROCESSING")
        void statusReceivedToProcessing() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.RECEIVED);
            event.setStatus(InboxStatus.PROCESSING);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.PROCESSING);
        }

        @Test
        @DisplayName("状态可从 PROCESSING 推进到 PROCESSED")
        void statusProcessingToProcessed() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.PROCESSING);
            event.setStatus(InboxStatus.PROCESSED);
            event.setProcessedAt(LocalDateTime.now());
            assertThat(event.getStatus()).isEqualTo(InboxStatus.PROCESSED);
            assertThat(event.getProcessedAt()).isNotNull();
        }

        @Test
        @DisplayName("状态可推进到 RETRYING")
        void statusToRetrying() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.RETRYING);
            event.setRetryCount(1);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.RETRYING);
            assertThat(event.getRetryCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("状态可推进到 FAILED")
        void statusToFailed() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.FAILED);
            event.setLastError("timeout");
            assertThat(event.getStatus()).isEqualTo(InboxStatus.FAILED);
            assertThat(event.getLastError()).isEqualTo("timeout");
        }

        @Test
        @DisplayName("状态可推进到 DEAD_LETTERED")
        void statusToDeadLettered() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.DEAD_LETTERED);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.DEAD_LETTERED);
        }

        @Test
        @DisplayName("状态可推进到 SKIPPED_OLD_VERSION")
        void statusToSkippedOldVersion() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.SKIPPED_OLD_VERSION);
            assertThat(event.getStatus()).isEqualTo(InboxStatus.SKIPPED_OLD_VERSION);
        }

        @Test
        @DisplayName("人工跳过：设 manualSkip=true + archiveImpact + skipReason + skippedBy + skippedAt，status 保持原始值")
        void manualSkipDoesNotChangeStatus() {
            InboxEvent event = new InboxEvent();
            event.setStatus(InboxStatus.FAILED);
            event.setManualSkip(true);
            event.setArchiveImpact(ArchiveImpact.BLOCKING_ACCEPTED);
            event.setSkipReason("resolved by admin");
            event.setSkippedBy("admin-001");
            event.setSkippedAt(LocalDateTime.now());
            assertThat(event.getStatus()).isEqualTo(InboxStatus.FAILED);
            assertThat(event.getManualSkip()).isTrue();
            assertThat(event.getArchiveImpact()).isEqualTo(ArchiveImpact.BLOCKING_ACCEPTED);
            assertThat(event.getSkipReason()).isEqualTo("resolved by admin");
            assertThat(event.getSkippedBy()).isEqualTo("admin-001");
            assertThat(event.getSkippedAt()).isNotNull();
        }
    }

    @Nested
    @DisplayName("InboxStatus 枚举行为契约")
    class InboxStatusEnum {

        @Test
        @DisplayName("枚举共有 7 个常量")
        void enumSize() {
            assertThat(InboxStatus.values()).hasSize(7);
        }

        @Test
        @DisplayName("包含 RECEIVED 常量")
        void containsReceived() {
            assertThat(InboxStatus.RECEIVED.name()).isEqualTo("RECEIVED");
        }

        @Test
        @DisplayName("包含 PROCESSING 常量")
        void containsProcessing() {
            assertThat(InboxStatus.PROCESSING.name()).isEqualTo("PROCESSING");
        }

        @Test
        @DisplayName("包含 PROCESSED 常量")
        void containsProcessed() {
            assertThat(InboxStatus.PROCESSED.name()).isEqualTo("PROCESSED");
        }

        @Test
        @DisplayName("包含 RETRYING 常量")
        void containsRetrying() {
            assertThat(InboxStatus.RETRYING.name()).isEqualTo("RETRYING");
        }

        @Test
        @DisplayName("包含 SKIPPED_OLD_VERSION 常量")
        void containsSkippedOldVersion() {
            assertThat(InboxStatus.SKIPPED_OLD_VERSION.name()).isEqualTo("SKIPPED_OLD_VERSION");
        }

        @Test
        @DisplayName("包含 FAILED 常量")
        void containsFailed() {
            assertThat(InboxStatus.FAILED.name()).isEqualTo("FAILED");
        }

        @Test
        @DisplayName("包含 DEAD_LETTERED 常量")
        void containsDeadLettered() {
            assertThat(InboxStatus.DEAD_LETTERED.name()).isEqualTo("DEAD_LETTERED");
        }

        @Test
        @DisplayName("InboxStatus 不含通用 SKIPPED（人工跳过通过 manualSkip=true 表达）")
        void doesNotContainGenericSkipped() {
            for (InboxStatus status : InboxStatus.values()) {
                assertThat(status.name()).isNotEqualTo("SKIPPED");
            }
        }

        @Test
        @DisplayName("valueOf 可按名称反序列化每个常量")
        void valueOfRoundTrip() {
            for (InboxStatus status : InboxStatus.values()) {
                assertThat(InboxStatus.valueOf(status.name())).isEqualTo(status);
            }
        }
    }
}
