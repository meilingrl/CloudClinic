package com.neusoft.cloudclinic.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.api.ErrorDetail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BusinessExceptionTest {

    @Nested
    @DisplayName("构造函数：BusinessException(ErrorCode)")
    class SingleArgConstructor {

        @Test
        @DisplayName("errorCode 正确赋值")
        void errorCodeSet() {
            BusinessException ex = new BusinessException(ErrorCode.NOT_FOUND);
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND);
        }

        @Test
        @DisplayName("detailMessage 取 errorCode.message()")
        void detailMessageFromErrorCode() {
            BusinessException ex = new BusinessException(ErrorCode.NOT_FOUND);
            assertThat(ex.getDetailMessage()).isEqualTo("资源不存在");
        }

        @Test
        @DisplayName("errorDetail 为 null")
        void errorDetailIsNull() {
            BusinessException ex = new BusinessException(ErrorCode.NOT_FOUND);
            assertThat(ex.getErrorDetail()).isNull();
        }

        @Test
        @DisplayName("RuntimeException.getMessage() 返回 detailMessage")
        void runtimeExceptionMessage() {
            BusinessException ex = new BusinessException(ErrorCode.NOT_FOUND);
            assertThat(ex.getMessage()).isEqualTo("资源不存在");
        }
    }

    @Nested
    @DisplayName("构造函数：BusinessException(ErrorCode, String)")
    class TwoArgConstructor {

        @Test
        @DisplayName("自定义 detailMessage 生效")
        void customDetailMessage() {
            BusinessException ex = new BusinessException(ErrorCode.VALIDATION_FAILED, "邮箱格式不正确");
            assertThat(ex.getDetailMessage()).isEqualTo("邮箱格式不正确");
        }

        @Test
        @DisplayName("errorDetail 为 null")
        void errorDetailIsNull() {
            BusinessException ex = new BusinessException(ErrorCode.VALIDATION_FAILED, "自定义消息");
            assertThat(ex.getErrorDetail()).isNull();
        }

        @Test
        @DisplayName("errorCode 正确赋值")
        void errorCodeSet() {
            BusinessException ex = new BusinessException(ErrorCode.VALIDATION_FAILED, "自定义");
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED);
        }
    }

    @Nested
    @DisplayName("构造函数：BusinessException(ErrorCode, String, ErrorDetail)")
    class ThreeArgConstructor {

        @Test
        @DisplayName("errorDetail 正确赋值")
        void errorDetailSet() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", true, "action");
            BusinessException ex = new BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE, "下游异常", detail);
            assertThat(ex.getErrorDetail()).isSameAs(detail);
        }

        @Test
        @DisplayName("errorCode 和 detailMessage 正确赋值")
        void otherFieldsSet() {
            ErrorDetail detail = ErrorDetail.of("svc", "stage", "reason", true, "action");
            BusinessException ex = new BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE, "下游异常", detail);
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DOWNSTREAM_UNAVAILABLE);
            assertThat(ex.getDetailMessage()).isEqualTo("下游异常");
        }
    }

    @Nested
    @DisplayName("不可变性")
    class Immutability {

        @Test
        @DisplayName("errorCode 为 final，不可修改")
        void errorCodeIsFinal() throws NoSuchFieldException {
            java.lang.reflect.Field field = BusinessException.class.getDeclaredField("errorCode");
            assertThat(java.lang.reflect.Modifier.isFinal(field.getModifiers())).isTrue();
        }

        @Test
        @DisplayName("detailMessage 为 final，不可修改")
        void detailMessageIsFinal() throws NoSuchFieldException {
            java.lang.reflect.Field field = BusinessException.class.getDeclaredField("detailMessage");
            assertThat(java.lang.reflect.Modifier.isFinal(field.getModifiers())).isTrue();
        }

        @Test
        @DisplayName("errorDetail 为 final，不可修改")
        void errorDetailIsFinal() throws NoSuchFieldException {
            java.lang.reflect.Field field = BusinessException.class.getDeclaredField("errorDetail");
            assertThat(java.lang.reflect.Modifier.isFinal(field.getModifiers())).isTrue();
        }
    }

    @Test
    @DisplayName("BusinessException 是 RuntimeException 的子类")
    void extendsRuntimeException() {
        assertThat(RuntimeException.class).isAssignableFrom(BusinessException.class);
    }
}
