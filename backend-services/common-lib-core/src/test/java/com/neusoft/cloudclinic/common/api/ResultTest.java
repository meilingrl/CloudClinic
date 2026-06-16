package com.neusoft.cloudclinic.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ResultTest {

    @Nested
    @DisplayName("success(T data)")
    class SuccessWithData {

        @Test
        @DisplayName("code 固定为 SUCCESS")
        void codeIsSuccess() {
            Result<String> result = Result.success("hello");
            assertThat(result.getCode()).isEqualTo("SUCCESS");
        }

        @Test
        @DisplayName("message 默认为 操作成功")
        void defaultMessage() {
            Result<String> result = Result.success("hello");
            assertThat(result.getMessage()).isEqualTo("操作成功");
        }

        @Test
        @DisplayName("data 为传入值")
        void dataIsValue() {
            Result<String> result = Result.success("hello");
            assertThat(result.getData()).isEqualTo("hello");
        }

        @Test
        @DisplayName("data 允许为 null")
        void dataCanBeNull() {
            Result<Void> result = Result.success(null);
            assertThat(result.getData()).isNull();
        }

        @Test
        @DisplayName("traceId 非空")
        void traceIdNotNull() {
            Result<String> result = Result.success("hello");
            assertThat(result.getTraceId()).isNotBlank();
        }

        @Test
        @DisplayName("timestamp 接近当前时间")
        void timestampNearNow() {
            Instant before = Instant.now();
            Result<String> result = Result.success("hello");
            Instant after = Instant.now();
            assertThat(result.getTimestamp()).isBetween(before, after);
        }

        @Test
        @DisplayName("error 为 null")
        void errorIsNull() {
            Result<String> result = Result.success("hello");
            assertThat(result.getError()).isNull();
        }
    }

    @Nested
    @DisplayName("success(String message, T data)")
    class SuccessWithMessage {

        @Test
        @DisplayName("自定义 message 生效")
        void customMessage() {
            Result<String> result = Result.success("自定义成功", "hello");
            assertThat(result.getMessage()).isEqualTo("自定义成功");
        }

        @Test
        @DisplayName("code 仍为 SUCCESS")
        void codeStillSuccess() {
            Result<String> result = Result.success("自定义成功", "hello");
            assertThat(result.getCode()).isEqualTo("SUCCESS");
        }
    }

    @Nested
    @DisplayName("failure(ErrorCode)")
    class FailureWithErrorCode {

        @Test
        @DisplayName("code 为枚举名称")
        void codeIsEnumName() {
            Result<Void> result = Result.failure(ErrorCode.NOT_FOUND);
            assertThat(result.getCode()).isEqualTo("NOT_FOUND");
        }

        @Test
        @DisplayName("message 为枚举描述")
        void messageIsEnumMessage() {
            Result<Void> result = Result.failure(ErrorCode.NOT_FOUND);
            assertThat(result.getMessage()).isEqualTo("资源不存在");
        }

        @Test
        @DisplayName("data 永远为 null")
        void dataAlwaysNull() {
            Result<Void> result = Result.failure(ErrorCode.NOT_FOUND);
            assertThat(result.getData()).isNull();
        }

        @Test
        @DisplayName("traceId 非空")
        void traceIdNotNull() {
            Result<Void> result = Result.failure(ErrorCode.NOT_FOUND);
            assertThat(result.getTraceId()).isNotBlank();
        }

        @Test
        @DisplayName("error 为 null")
        void errorIsNull() {
            Result<Void> result = Result.failure(ErrorCode.NOT_FOUND);
            assertThat(result.getError()).isNull();
        }
    }

    @Nested
    @DisplayName("failure(ErrorCode, String message)")
    class FailureWithCustomMessage {

        @Test
        @DisplayName("自定义 message 覆盖枚举默认消息")
        void customMessageOverridesDefault() {
            Result<Void> result = Result.failure(ErrorCode.VALIDATION_FAILED, "自定义错误");
            assertThat(result.getMessage()).isEqualTo("自定义错误");
        }

        @Test
        @DisplayName("code 仍为枚举名称")
        void codeStillEnumName() {
            Result<Void> result = Result.failure(ErrorCode.VALIDATION_FAILED, "自定义错误");
            assertThat(result.getCode()).isEqualTo("VALIDATION_FAILED");
        }
    }

    @Nested
    @DisplayName("failureWithDetail(ErrorCode, String, ErrorDetail)")
    class FailureWithDetail {

        @Test
        @DisplayName("error 字段为传入的 ErrorDetail")
        void errorDetailSet() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", true, "retry");
            Result<Void> result = Result.failureWithDetail(ErrorCode.DOWNSTREAM_UNAVAILABLE, "下游异常", detail);
            assertThat(result.getError()).isSameAs(detail);
        }

        @Test
        @DisplayName("data 仍为 null")
        void dataIsNull() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", true, "retry");
            Result<Void> result = Result.failureWithDetail(ErrorCode.DOWNSTREAM_UNAVAILABLE, "下游异常", detail);
            assertThat(result.getData()).isNull();
        }

        @Test
        @DisplayName("code 为枚举名称")
        void codeIsEnumName() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", true, "retry");
            Result<Void> result = Result.failureWithDetail(ErrorCode.DOWNSTREAM_UNAVAILABLE, "下游异常", detail);
            assertThat(result.getCode()).isEqualTo("DOWNSTREAM_UNAVAILABLE");
        }
    }

    @Nested
    @DisplayName("状态交互：success 和 failure 的 traceId 不同")
    class TraceIdUniqueness {

        @Test
        @DisplayName("两次调用产生不同 traceId")
        void differentTraceIds() {
            Result<Void> r1 = Result.failure(ErrorCode.INTERNAL_ERROR);
            Result<Void> r2 = Result.failure(ErrorCode.INTERNAL_ERROR);
            assertThat(r1.getTraceId()).isNotEqualTo(r2.getTraceId());
        }
    }
}
