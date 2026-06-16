package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SecurityConstantsTest {

    @Nested
    @DisplayName("常量值行为契约")
    class ConstantValues {

        @Test
        @DisplayName("AUTHORIZATION_HEADER 值为 Authorization")
        void authorizationHeader() {
            assertThat(SecurityConstants.AUTHORIZATION_HEADER).isEqualTo("Authorization");
        }

        @Test
        @DisplayName("BEARER_PREFIX 值为 'Bearer '")
        void bearerPrefix() {
            assertThat(SecurityConstants.BEARER_PREFIX).isEqualTo("Bearer ");
        }

        @Test
        @DisplayName("BEARER_PREFIX_LENGTH 值为 7")
        void bearerPrefixLength() {
            assertThat(SecurityConstants.BEARER_PREFIX_LENGTH).isEqualTo(7);
        }

        @Test
        @DisplayName("BEARER_PREFIX_LENGTH 与 BEARER_PREFIX 长度一致")
        void bearerPrefixLengthMatchesPrefix() {
            assertThat(SecurityConstants.BEARER_PREFIX_LENGTH)
                    .isEqualTo(SecurityConstants.BEARER_PREFIX.length());
        }

        @Test
        @DisplayName("X_ACCOUNT_ID 值为 X-Account-Id")
        void xAccountId() {
            assertThat(SecurityConstants.X_ACCOUNT_ID).isEqualTo("X-Account-Id");
        }

        @Test
        @DisplayName("X_ACTIVE_ROLE 值为 X-Active-Role")
        void xActiveRole() {
            assertThat(SecurityConstants.X_ACTIVE_ROLE).isEqualTo("X-Active-Role");
        }

        @Test
        @DisplayName("X_TENANT 值为 X-Tenant")
        void xTenant() {
            assertThat(SecurityConstants.X_TENANT).isEqualTo("X-Tenant");
        }

        @Test
        @DisplayName("X_PERMISSIONS_VERSION 值为 X-Permissions-Version")
        void xPermissionsVersion() {
            assertThat(SecurityConstants.X_PERMISSIONS_VERSION).isEqualTo("X-Permissions-Version");
        }

        @Test
        @DisplayName("X_TRACE_ID 值为 X-Trace-Id")
        void xTraceId() {
            assertThat(SecurityConstants.X_TRACE_ID).isEqualTo("X-Trace-Id");
        }

        @Test
        @DisplayName("X_CALLER_SERVICE 值为 X-Caller-Service")
        void xCallerService() {
            assertThat(SecurityConstants.X_CALLER_SERVICE).isEqualTo("X-Caller-Service");
        }

        @Test
        @DisplayName("X_SERVICE_SCOPE 值为 X-Service-Scope")
        void xServiceScope() {
            assertThat(SecurityConstants.X_SERVICE_SCOPE).isEqualTo("X-Service-Scope");
        }
    }

    @Nested
    @DisplayName("私有构造行为契约")
    class PrivateConstructor {

        @Test
        @DisplayName("私有构造禁止实例化：构造器访问修饰符为 private")
        void constructorIsPrivate() throws Exception {
            Constructor<SecurityConstants> constructor = SecurityConstants.class.getDeclaredConstructor();
            assertThat(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers())).isTrue();
        }

        @Test
        @DisplayName("私有构造禁止实例化：不调用 setAccessible 时抛 IllegalAccessException")
        void throwsWithoutSetAccessible() throws Exception {
            Constructor<SecurityConstants> constructor = SecurityConstants.class.getDeclaredConstructor();
            assertThatThrownBy(() -> constructor.newInstance())
                    .isInstanceOf(IllegalAccessException.class);
        }
    }
}
