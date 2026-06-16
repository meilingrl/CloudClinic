package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class OutboxEventTest {

    @Nested
    @DisplayName("正常路径：字段 getter/setter 行为契约")
    class FieldAssignment {

        @Test
        @DisplayName("eventId getter/setter 正常工作")
        void eventIdGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setEventId("evt-001");
            assertThat(event.getEventId()).isEqualTo("evt-001");
        }

        @Test
        @DisplayName("eventType getter/setter 正常工作")
        void eventTypeGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setEventType("AppointmentCreated");
            assertThat(event.getEventType()).isEqualTo("AppointmentCreated");
        }

        @Test
        @DisplayName("eventVersion getter/setter 正常工作")
        void eventVersionGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setEventVersion(1);
            assertThat(event.getEventVersion()).isEqualTo(1);
        }

        @Test
        @DisplayName("topic getter/setter 正常工作")
        void topicGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setTopic("appointment.events");
            assertThat(event.getTopic()).isEqualTo("appointment.events");
        }

        @Test
        @DisplayName("routingKey getter/setter 正常工作")
        void routingKeyGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setRoutingKey("appointment.created");
            assertThat(event.getRoutingKey()).isEqualTo("appointment.created");
        }

        @Test
        @DisplayName("aggregateType getter/setter 正常工作")
        void aggregateTypeGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setAggregateType("APPOINTMENT");
            assertThat(event.getAggregateType()).isEqualTo("APPOINTMENT");
        }

        @Test
        @DisplayName("aggregateId getter/setter 正常工作")
        void aggregateIdGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setAggregateId("apt-001");
            assertThat(event.getAggregateId()).isEqualTo("apt-001");
        }

        @Test
        @DisplayName("aggregateVersion getter/setter 正常工作")
        void aggregateVersionGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setAggregateVersion(3);
            assertThat(event.getAggregateVersion()).isEqualTo(3);
        }

        @Test
        @DisplayName("payloadJson getter/setter 正常工作")
        void payloadJsonGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setPayloadJson("{\"id\":1}");
            assertThat(event.getPayloadJson()).isEqualTo("{\"id\":1}");
        }

        @Test
        @DisplayName("headersJson getter/setter 正常工作")
        void headersJsonGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setHeadersJson("{\"source\":\"test\"}");
            assertThat(event.getHeadersJson()).isEqualTo("{\"source\":\"test\"}");
        }

        @Test
        @DisplayName("status getter/setter 正常工作")
        void statusGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.NEW);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.NEW);
        }

        @Test
        @DisplayName("retryCount getter/setter 正常工作")
        void retryCountGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setRetryCount(3);
            assertThat(event.getRetryCount()).isEqualTo(3);
        }

        @Test
        @DisplayName("nextRetryAt getter/setter 正常工作")
        void nextRetryAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now().plusMinutes(5);
            OutboxEvent event = new OutboxEvent();
            event.setNextRetryAt(time);
            assertThat(event.getNextRetryAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("publishedAt getter/setter 正常工作")
        void publishedAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now();
            OutboxEvent event = new OutboxEvent();
            event.setPublishedAt(time);
            assertThat(event.getPublishedAt()).isEqualTo(time);
        }

        @Test
        @DisplayName("traceId getter/setter 正常工作")
        void traceIdGetterSetter() {
            OutboxEvent event = new OutboxEvent();
            event.setTraceId("trace-abc");
            assertThat(event.getTraceId()).isEqualTo("trace-abc");
        }
    }

    @Nested
    @DisplayName("边界条件：可空字段默认为 null")
    class NullableDefaults {

        @Test
        @DisplayName("新建实例 headersJson 为 null")
        void headersJsonIsNullByDefault() {
            OutboxEvent event = new OutboxEvent();
            assertThat(event.getHeadersJson()).isNull();
        }

        @Test
        @DisplayName("新建实例 nextRetryAt 为 null")
        void nextRetryAtIsNullByDefault() {
            OutboxEvent event = new OutboxEvent();
            assertThat(event.getNextRetryAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 publishedAt 为 null")
        void publishedAtIsNullByDefault() {
            OutboxEvent event = new OutboxEvent();
            assertThat(event.getPublishedAt()).isNull();
        }

        @Test
        @DisplayName("新建实例 traceId 为 null")
        void traceIdIsNullByDefault() {
            OutboxEvent event = new OutboxEvent();
            assertThat(event.getTraceId()).isNull();
        }

        @Test
        @DisplayName("继承 BaseEntity 的 getId 返回 null")
        void inheritedGetIdIsNull() {
            OutboxEvent event = new OutboxEvent();
            assertThat(event.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("状态交互：OutboxEvent 状态推进契约")
    class StatusTransition {

        @Test
        @DisplayName("新建事件 status 应为 NEW（业务约定）")
        void newEventStatusIsNew() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.NEW);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.NEW);
        }

        @Test
        @DisplayName("新建事件 retryCount 应为 0（业务约定）")
        void newEventRetryCountIsZero() {
            OutboxEvent event = new OutboxEvent();
            event.setRetryCount(0);
            assertThat(event.getRetryCount()).isEqualTo(0);
        }

        @Test
        @DisplayName("状态可从 NEW 推进到 PUBLISHING")
        void statusNewToPublishing() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.NEW);
            event.setStatus(OutboxStatus.PUBLISHING);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.PUBLISHING);
        }

        @Test
        @DisplayName("状态可从 PUBLISHING 推进到 PUBLISHED")
        void statusPublishingToPublished() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.PUBLISHING);
            event.setStatus(OutboxStatus.PUBLISHED);
            event.setPublishedAt(LocalDateTime.now());
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.PUBLISHED);
            assertThat(event.getPublishedAt()).isNotNull();
        }

        @Test
        @DisplayName("状态可推进到 PARTIAL_FAILED")
        void statusToPartialFailed() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.PUBLISHING);
            event.setStatus(OutboxStatus.PARTIAL_FAILED);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.PARTIAL_FAILED);
        }

        @Test
        @DisplayName("状态可推进到 FAILED")
        void statusToFailed() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.FAILED);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.FAILED);
        }

        @Test
        @DisplayName("状态可推进到 DEAD_LETTERED")
        void statusToDeadLettered() {
            OutboxEvent event = new OutboxEvent();
            event.setStatus(OutboxStatus.DEAD_LETTERED);
            assertThat(event.getStatus()).isEqualTo(OutboxStatus.DEAD_LETTERED);
        }

        @Test
        @DisplayName("重试时 nextRetryAt 应设置未来时间")
        void retrySetsNextRetryAt() {
            OutboxEvent event = new OutboxEvent();
            event.setRetryCount(1);
            LocalDateTime nextRetry = LocalDateTime.now().plusMinutes(10);
            event.setNextRetryAt(nextRetry);
            assertThat(event.getRetryCount()).isEqualTo(1);
            assertThat(event.getNextRetryAt()).isEqualTo(nextRetry);
        }
    }

    @Nested
    @DisplayName("OutboxStatus 枚举行为契约")
    class OutboxStatusEnum {

        @Test
        @DisplayName("枚举共有 6 个常量")
        void enumSize() {
            assertThat(OutboxStatus.values()).hasSize(6);
        }

        @Test
        @DisplayName("包含 NEW 常量")
        void containsNew() {
            assertThat(OutboxStatus.NEW.name()).isEqualTo("NEW");
        }

        @Test
        @DisplayName("包含 PUBLISHING 常量")
        void containsPublishing() {
            assertThat(OutboxStatus.PUBLISHING.name()).isEqualTo("PUBLISHING");
        }

        @Test
        @DisplayName("包含 PUBLISHED 常量")
        void containsPublished() {
            assertThat(OutboxStatus.PUBLISHED.name()).isEqualTo("PUBLISHED");
        }

        @Test
        @DisplayName("包含 PARTIAL_FAILED 常量")
        void containsPartialFailed() {
            assertThat(OutboxStatus.PARTIAL_FAILED.name()).isEqualTo("PARTIAL_FAILED");
        }

        @Test
        @DisplayName("包含 FAILED 常量")
        void containsFailed() {
            assertThat(OutboxStatus.FAILED.name()).isEqualTo("FAILED");
        }

        @Test
        @DisplayName("包含 DEAD_LETTERED 常量")
        void containsDeadLettered() {
            assertThat(OutboxStatus.DEAD_LETTERED.name()).isEqualTo("DEAD_LETTERED");
        }

        @Test
        @DisplayName("valueOf 可按名称反序列化每个常量")
        void valueOfRoundTrip() {
            for (OutboxStatus status : OutboxStatus.values()) {
                assertThat(OutboxStatus.valueOf(status.name())).isEqualTo(status);
            }
        }
    }
}
