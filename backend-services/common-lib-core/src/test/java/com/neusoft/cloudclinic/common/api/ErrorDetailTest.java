package com.neusoft.cloudclinic.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ErrorDetailTest {

    @Nested
    @DisplayName("静态工厂方法 of()")
    class StaticFactory {

        @Test
        @DisplayName("所有字段正确赋值")
        void allFieldsSet() {
            ErrorDetail detail = ErrorDetail.of("user-svc", "validation", "invalid email", true, "请修正邮箱");
            assertThat(detail.getService()).isEqualTo("user-svc");
            assertThat(detail.getStage()).isEqualTo("validation");
            assertThat(detail.getReason()).isEqualTo("invalid email");
            assertThat(detail.isRetryable()).isTrue();
            assertThat(detail.getRequiredAction()).isEqualTo("请修正邮箱");
        }

        @Test
        @DisplayName("retryable=false 正确赋值")
        void retryableFalse() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", false, "action");
            assertThat(detail.isRetryable()).isFalse();
        }

        @Test
        @DisplayName("字段允许 null 值")
        void nullFieldsAllowed() {
            ErrorDetail detail = ErrorDetail.of(null, null, null, false, null);
            assertThat(detail.getService()).isNull();
            assertThat(detail.getStage()).isNull();
            assertThat(detail.getReason()).isNull();
            assertThat(detail.getRequiredAction()).isNull();
        }
    }
}
