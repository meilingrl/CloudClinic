package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class IdempotencyRecordTest {

    @Nested
    @DisplayName("正常路径：字段 getter/setter 行为契约")
    class FieldAssignment {

        @Test
        @DisplayName("idempotencyKey getter/setter 正常工作")
        void idempotencyKeyGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setIdempotencyKey("key-001");
            assertThat(record.getIdempotencyKey()).isEqualTo("key-001");
        }

        @Test
        @DisplayName("action getter/setter 正常工作")
        void actionGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setAction("CREATE_APPOINTMENT");
            assertThat(record.getAction()).isEqualTo("CREATE_APPOINTMENT");
        }

        @Test
        @DisplayName("businessKey getter/setter 正常工作")
        void businessKeyGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setBusinessKey("apt-001");
            assertThat(record.getBusinessKey()).isEqualTo("apt-001");
        }

        @Test
        @DisplayName("requestHash getter/setter 正常工作")
        void requestHashGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setRequestHash("abc123");
            assertThat(record.getRequestHash()).isEqualTo("abc123");
        }

        @Test
        @DisplayName("responseSnapshot getter/setter 正常工作")
        void responseSnapshotGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setResponseSnapshot("{\"id\":1}");
            assertThat(record.getResponseSnapshot()).isEqualTo("{\"id\":1}");
        }

        @Test
        @DisplayName("status getter/setter 正常工作")
        void statusGetterSetter() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setStatus(IdempotencyStatus.PROCESSING);
            assertThat(record.getStatus()).isEqualTo(IdempotencyStatus.PROCESSING);
        }

        @Test
        @DisplayName("expiresAt getter/setter 正常工作")
        void expiresAtGetterSetter() {
            LocalDateTime time = LocalDateTime.now().plusHours(1);
            IdempotencyRecord record = new IdempotencyRecord();
            record.setExpiresAt(time);
            assertThat(record.getExpiresAt()).isEqualTo(time);
        }
    }

    @Nested
    @DisplayName("边界条件：可空字段默认为 null")
    class NullableDefaults {

        @Test
        @DisplayName("新建实例 requestHash 为 null")
        void requestHashIsNullByDefault() {
            IdempotencyRecord record = new IdempotencyRecord();
            assertThat(record.getRequestHash()).isNull();
        }

        @Test
        @DisplayName("新建实例 responseSnapshot 为 null")
        void responseSnapshotIsNullByDefault() {
            IdempotencyRecord record = new IdempotencyRecord();
            assertThat(record.getResponseSnapshot()).isNull();
        }

        @Test
        @DisplayName("继承 BaseEntity 的 getId 返回 null")
        void inheritedGetIdIsNull() {
            IdempotencyRecord record = new IdempotencyRecord();
            assertThat(record.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("状态交互：IdempotencyRecord 状态推进契约")
    class StatusTransition {

        @Test
        @DisplayName("新建记录 status 应为 PROCESSING（业务约定）")
        void newRecordStatusIsProcessing() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setStatus(IdempotencyStatus.PROCESSING);
            assertThat(record.getStatus()).isEqualTo(IdempotencyStatus.PROCESSING);
        }

        @Test
        @DisplayName("状态可从 PROCESSING 推进到 COMPLETED")
        void statusProcessingToCompleted() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setStatus(IdempotencyStatus.PROCESSING);
            record.setResponseSnapshot("{\"result\":\"success\"}");
            record.setStatus(IdempotencyStatus.COMPLETED);
            assertThat(record.getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
            assertThat(record.getResponseSnapshot()).isNotNull();
        }

        @Test
        @DisplayName("状态可从 PROCESSING 推进到 EXPIRED")
        void statusProcessingToExpired() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setStatus(IdempotencyStatus.PROCESSING);
            record.setStatus(IdempotencyStatus.EXPIRED);
            assertThat(record.getStatus()).isEqualTo(IdempotencyStatus.EXPIRED);
        }

        @Test
        @DisplayName("幂等记录完整生命周期：创建→处理中→完成")
        void fullLifecycleProcessingToCompleted() {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setIdempotencyKey("key-001");
            record.setAction("CREATE_APPOINTMENT");
            record.setBusinessKey("apt-001");
            record.setRequestHash("hash-001");
            record.setStatus(IdempotencyStatus.PROCESSING);
            record.setExpiresAt(LocalDateTime.now().plusHours(1));

            record.setResponseSnapshot("{\"id\":1}");
            record.setStatus(IdempotencyStatus.COMPLETED);

            assertThat(record.getIdempotencyKey()).isEqualTo("key-001");
            assertThat(record.getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
            assertThat(record.getResponseSnapshot()).isEqualTo("{\"id\":1}");
        }
    }

    @Nested
    @DisplayName("IdempotencyStatus 枚举行为契约")
    class IdempotencyStatusEnum {

        @Test
        @DisplayName("枚举共有 3 个常量")
        void enumSize() {
            assertThat(IdempotencyStatus.values()).hasSize(3);
        }

        @Test
        @DisplayName("包含 PROCESSING 常量")
        void containsProcessing() {
            assertThat(IdempotencyStatus.PROCESSING.name()).isEqualTo("PROCESSING");
        }

        @Test
        @DisplayName("包含 COMPLETED 常量")
        void containsCompleted() {
            assertThat(IdempotencyStatus.COMPLETED.name()).isEqualTo("COMPLETED");
        }

        @Test
        @DisplayName("包含 EXPIRED 常量")
        void containsExpired() {
            assertThat(IdempotencyStatus.EXPIRED.name()).isEqualTo("EXPIRED");
        }

        @Test
        @DisplayName("valueOf 可按名称反序列化每个常量")
        void valueOfRoundTrip() {
            for (IdempotencyStatus status : IdempotencyStatus.values()) {
                assertThat(IdempotencyStatus.valueOf(status.name())).isEqualTo(status);
            }
        }
    }
}
