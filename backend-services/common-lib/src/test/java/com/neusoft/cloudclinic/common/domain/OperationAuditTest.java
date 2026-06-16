package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class OperationAuditTest {

    @Nested
    @DisplayName("正常路径：字段 getter/setter 行为契约")
    class FieldAssignment {

        @Test
        @DisplayName("operationType getter/setter 正常工作")
        void operationTypeGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setOperationType("CREATE");
            assertThat(audit.getOperationType()).isEqualTo("CREATE");
        }

        @Test
        @DisplayName("businessType getter/setter 正常工作")
        void businessTypeGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setBusinessType("APPOINTMENT");
            assertThat(audit.getBusinessType()).isEqualTo("APPOINTMENT");
        }

        @Test
        @DisplayName("businessId getter/setter 正常工作")
        void businessIdGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setBusinessId("apt-001");
            assertThat(audit.getBusinessId()).isEqualTo("apt-001");
        }

        @Test
        @DisplayName("operatorId getter/setter 正常工作")
        void operatorIdGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setOperatorId("user-001");
            assertThat(audit.getOperatorId()).isEqualTo("user-001");
        }

        @Test
        @DisplayName("operatorRole getter/setter 正常工作")
        void operatorRoleGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setOperatorRole("DOCTOR");
            assertThat(audit.getOperatorRole()).isEqualTo("DOCTOR");
        }

        @Test
        @DisplayName("traceId getter/setter 正常工作")
        void traceIdGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setTraceId("trace-001");
            assertThat(audit.getTraceId()).isEqualTo("trace-001");
        }

        @Test
        @DisplayName("detailJson getter/setter 正常工作")
        void detailJsonGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setDetailJson("{\"action\":\"create\"}");
            assertThat(audit.getDetailJson()).isEqualTo("{\"action\":\"create\"}");
        }

        @Test
        @DisplayName("result getter/setter 正常工作")
        void resultGetterSetter() {
            OperationAudit audit = new OperationAudit();
            audit.setResult("SUCCESS");
            assertThat(audit.getResult()).isEqualTo("SUCCESS");
        }
    }

    @Nested
    @DisplayName("边界条件：可空字段默认为 null")
    class NullableDefaults {

        @Test
        @DisplayName("新建实例 operatorRole 为 null")
        void operatorRoleIsNullByDefault() {
            OperationAudit audit = new OperationAudit();
            assertThat(audit.getOperatorRole()).isNull();
        }

        @Test
        @DisplayName("新建实例 traceId 为 null")
        void traceIdIsNullByDefault() {
            OperationAudit audit = new OperationAudit();
            assertThat(audit.getTraceId()).isNull();
        }

        @Test
        @DisplayName("新建实例 detailJson 为 null")
        void detailJsonIsNullByDefault() {
            OperationAudit audit = new OperationAudit();
            assertThat(audit.getDetailJson()).isNull();
        }

        @Test
        @DisplayName("新建实例 result 为 null")
        void resultIsNullByDefault() {
            OperationAudit audit = new OperationAudit();
            assertThat(audit.getResult()).isNull();
        }

        @Test
        @DisplayName("继承 BaseEntity 的 getId 返回 null")
        void inheritedGetIdIsNull() {
            OperationAudit audit = new OperationAudit();
            assertThat(audit.getId()).isNull();
        }
    }

    @Nested
    @DisplayName("状态交互：OperationAudit 完整审计记录构建")
    class AuditRecordConstruction {

        @Test
        @DisplayName("构建完整审计记录，所有字段可正确赋值和读取")
        void fullAuditRecordConstruction() {
            OperationAudit audit = new OperationAudit();
            audit.setOperationType("UPDATE");
            audit.setBusinessType("APPOINTMENT");
            audit.setBusinessId("apt-001");
            audit.setOperatorId("user-001");
            audit.setOperatorRole("DOCTOR");
            audit.setTraceId("trace-abc");
            audit.setDetailJson("{\"field\":\"status\",\"old\":\"PENDING\",\"new\":\"CONFIRMED\"}");
            audit.setResult("SUCCESS");

            assertThat(audit.getOperationType()).isEqualTo("UPDATE");
            assertThat(audit.getBusinessType()).isEqualTo("APPOINTMENT");
            assertThat(audit.getBusinessId()).isEqualTo("apt-001");
            assertThat(audit.getOperatorId()).isEqualTo("user-001");
            assertThat(audit.getOperatorRole()).isEqualTo("DOCTOR");
            assertThat(audit.getTraceId()).isEqualTo("trace-abc");
            assertThat(audit.getDetailJson()).contains("PENDING");
            assertThat(audit.getResult()).isEqualTo("SUCCESS");
        }

        @Test
        @DisplayName("审计记录独立，互不影响")
        void twoAuditRecordsAreIndependent() {
            OperationAudit audit1 = new OperationAudit();
            audit1.setOperationType("CREATE");
            audit1.setBusinessId("apt-001");

            OperationAudit audit2 = new OperationAudit();
            audit2.setOperationType("DELETE");
            audit2.setBusinessId("apt-002");

            assertThat(audit1.getOperationType()).isEqualTo("CREATE");
            assertThat(audit2.getOperationType()).isEqualTo("DELETE");
            assertThat(audit1.getBusinessId()).isEqualTo("apt-001");
            assertThat(audit2.getBusinessId()).isEqualTo("apt-002");
        }
    }
}
