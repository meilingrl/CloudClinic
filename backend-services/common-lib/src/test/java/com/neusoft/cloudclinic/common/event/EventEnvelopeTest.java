package com.neusoft.cloudclinic.common.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EventEnvelopeTest {

    @Nested
    @DisplayName("正常路径：全参构造行为契约")
    class AllArgsConstructor {

        @Test
        @DisplayName("全参构造正确设置所有字段")
        void allFieldsSet() {
            LocalDateTime now = LocalDateTime.now();
            EventEnvelope<String> envelope = new EventEnvelope<>(
                    "evt-001", "AppointmentCreated", 1,
                    "appointment-service", now, "trace-001",
                    "tenant1", "user-001", "DOCTOR",
                    "APPOINTMENT", "apt-001", 2,
                    "idem-001", "payload-data"
            );

            assertThat(envelope.getEventId()).isEqualTo("evt-001");
            assertThat(envelope.getEventType()).isEqualTo("AppointmentCreated");
            assertThat(envelope.getEventVersion()).isEqualTo(1);
            assertThat(envelope.getProducer()).isEqualTo("appointment-service");
            assertThat(envelope.getOccurredAt()).isEqualTo(now);
            assertThat(envelope.getTraceId()).isEqualTo("trace-001");
            assertThat(envelope.getTenant()).isEqualTo("tenant1");
            assertThat(envelope.getOperatorId()).isEqualTo("user-001");
            assertThat(envelope.getOperatorRole()).isEqualTo("DOCTOR");
            assertThat(envelope.getBusinessType()).isEqualTo("APPOINTMENT");
            assertThat(envelope.getBusinessId()).isEqualTo("apt-001");
            assertThat(envelope.getAggregateVersion()).isEqualTo(2);
            assertThat(envelope.getIdempotencyKey()).isEqualTo("idem-001");
            assertThat(envelope.getPayload()).isEqualTo("payload-data");
        }
    }

    @Nested
    @DisplayName("边界条件：无参构造行为契约")
    class NoArgsConstructor {

        @Test
        @DisplayName("无参构造所有字段为 null")
        void allFieldsNull() {
            EventEnvelope<String> envelope = new EventEnvelope<>();
            assertThat(envelope.getEventId()).isNull();
            assertThat(envelope.getEventType()).isNull();
            assertThat(envelope.getEventVersion()).isNull();
            assertThat(envelope.getProducer()).isNull();
            assertThat(envelope.getOccurredAt()).isNull();
            assertThat(envelope.getTraceId()).isNull();
            assertThat(envelope.getTenant()).isNull();
            assertThat(envelope.getOperatorId()).isNull();
            assertThat(envelope.getOperatorRole()).isNull();
            assertThat(envelope.getBusinessType()).isNull();
            assertThat(envelope.getBusinessId()).isNull();
            assertThat(envelope.getAggregateVersion()).isNull();
            assertThat(envelope.getIdempotencyKey()).isNull();
            assertThat(envelope.getPayload()).isNull();
        }
    }

    @Nested
    @DisplayName("正常路径：setter 行为契约")
    class SetterBehavior {

        @Test
        @DisplayName("setter 正常覆盖全参构造的字段")
        void setterOverridesConstructorValue() {
            EventEnvelope<String> envelope = new EventEnvelope<>(
                    "evt-001", "Type1", 1, "svc1", LocalDateTime.now(),
                    "trace1", "t1", "op1", "R1", "BT1", "B1", 1, "ik1", "p1"
            );
            envelope.setEventId("evt-002");
            envelope.setEventType("Type2");
            envelope.setEventVersion(2);
            assertThat(envelope.getEventId()).isEqualTo("evt-002");
            assertThat(envelope.getEventType()).isEqualTo("Type2");
            assertThat(envelope.getEventVersion()).isEqualTo(2);
        }

        @Test
        @DisplayName("setter 在无参构造实例上正常工作")
        void setterOnNoArgsInstance() {
            EventEnvelope<String> envelope = new EventEnvelope<>();
            envelope.setEventId("evt-003");
            envelope.setEventType("TestEvent");
            envelope.setEventVersion(3);
            envelope.setProducer("test-service");
            envelope.setOccurredAt(LocalDateTime.now());
            envelope.setTraceId("trace-003");
            envelope.setTenant("tenant2");
            envelope.setOperatorId("op-003");
            envelope.setOperatorRole("ADMIN");
            envelope.setBusinessType("ORDER");
            envelope.setBusinessId("ord-001");
            envelope.setAggregateVersion(5);
            envelope.setIdempotencyKey("idem-003");
            envelope.setPayload("test-payload");

            assertThat(envelope.getEventId()).isEqualTo("evt-003");
            assertThat(envelope.getProducer()).isEqualTo("test-service");
            assertThat(envelope.getTenant()).isEqualTo("tenant2");
            assertThat(envelope.getPayload()).isEqualTo("test-payload");
        }
    }

    @Nested
    @DisplayName("泛型行为契约：payload 类型安全")
    class GenericBehavior {

        @Test
        @DisplayName("payload 可以是 String 类型")
        void payloadCanBeString() {
            EventEnvelope<String> envelope = new EventEnvelope<>();
            envelope.setPayload("string-payload");
            assertThat(envelope.getPayload()).isEqualTo("string-payload");
        }

        @Test
        @DisplayName("payload 可以是 Integer 类型")
        void payloadCanBeInteger() {
            EventEnvelope<Integer> envelope = new EventEnvelope<>();
            envelope.setPayload(42);
            assertThat(envelope.getPayload()).isEqualTo(42);
        }

        @Test
        @DisplayName("payload 可以是自定义 POJO 类型")
        void payloadCanBeCustomPojo() {
            class TestPayload {
                String name = "test";
            }
            EventEnvelope<TestPayload> envelope = new EventEnvelope<>();
            TestPayload payload = new TestPayload();
            envelope.setPayload(payload);
            assertThat(envelope.getPayload()).isNotNull();
            assertThat(envelope.getPayload().name).isEqualTo("test");
        }

        @Test
        @DisplayName("不同泛型实例互不影响")
        void differentGenericInstancesAreIndependent() {
            EventEnvelope<String> envelope1 = new EventEnvelope<>();
            envelope1.setPayload("payload1");

            EventEnvelope<Integer> envelope2 = new EventEnvelope<>();
            envelope2.setPayload(99);

            assertThat(envelope1.getPayload()).isEqualTo("payload1");
            assertThat(envelope2.getPayload()).isEqualTo(99);
        }
    }

    @Nested
    @DisplayName("不可变数据载体契约：EventEnvelope 无状态变化方法")
    class ImmutableDataCarrier {

        @Test
        @DisplayName("EventEnvelope 是纯 POJO，不含业务逻辑方法")
        void isPurePojo() {
            EventEnvelope<String> envelope = new EventEnvelope<>();
            assertThat(envelope.getClass().getDeclaredMethods())
                    .allMatch(m -> m.getName().startsWith("get") || m.getName().startsWith("set"));
        }
    }
}
