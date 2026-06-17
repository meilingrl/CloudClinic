package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.web.context.request.NativeWebRequest;

class CurrentUserArgumentResolverTest {

    private JwtTokenProvider jwtTokenProvider;
    private JwtProperties jwtProperties;
    private CurrentUserArgumentResolver resolver;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        jwtProperties.setAccessTokenTtlSeconds(1800L);
        jwtProperties.setIssuer("cloudclinic");
        jwtTokenProvider = new JwtTokenProvider(jwtProperties);
        resolver = new CurrentUserArgumentResolver(jwtTokenProvider);
    }

    @AfterEach
    void tearDown() {
        CurrentUserHolder.clear();
    }

    @Nested
    @DisplayName("supportsParameter 行为契约")
    class SupportsParameter {

        @Test
        @DisplayName("正常路径：@CurrentUser CurrentUserInfo 参数返回 true")
        void returnsTrueForAnnotatedCurrentUserInfo() throws Exception {
            MethodParameter parameter = getMethodParameter("currentUserInfoParam", CurrentUserInfo.class);
            assertThat(resolver.supportsParameter(parameter)).isTrue();
        }

        @Test
        @DisplayName("非标注参数返回 false")
        void returnsFalseForNonAnnotated() throws Exception {
            MethodParameter parameter = getMethodParameter("nonAnnotatedParam", CurrentUserInfo.class);
            assertThat(resolver.supportsParameter(parameter)).isFalse();
        }

        @Test
        @DisplayName("非 CurrentUserInfo 类型参数返回 false")
        void returnsFalseForNonCurrentUserInfoType() throws Exception {
            MethodParameter parameter = getMethodParameter("nonCurrentUserInfoParam", String.class);
            assertThat(resolver.supportsParameter(parameter)).isFalse();
        }
    }

    @Nested
    @DisplayName("resolveArgument 行为契约")
    class ResolveArgument {

        @Test
        @DisplayName("正常路径：从 Bearer token 解析并返回 CurrentUserInfo")
        void returnsCurrentUserInfoFromValidToken() throws Exception {
            String token = jwtTokenProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    10L, 20L, 30L, 40L, "tenant1", 1L, 0L);

            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer " + token);

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isInstanceOf(CurrentUserInfo.class);
            CurrentUserInfo userInfo = (CurrentUserInfo) result;
            assertThat(userInfo.getAccountId()).isEqualTo(1L);
            assertThat(userInfo.getActiveRole()).isEqualTo("DOCTOR");
            assertThat(userInfo.getRoles()).containsExactlyInAnyOrder("DOCTOR");
            assertThat(userInfo.getPatientId()).isEqualTo(10L);
            assertThat(userInfo.getStaffId()).isEqualTo(20L);
            assertThat(userInfo.getDepartmentId()).isEqualTo(30L);
            assertThat(userInfo.getProfileId()).isEqualTo(40L);
            assertThat(userInfo.getTenant()).isEqualTo("tenant1");
            assertThat(userInfo.getPermissionsVersion()).isEqualTo(1L);
            assertThat(userInfo.getTokenVersion()).isEqualTo(0L);
        }

        @Test
        @DisplayName("边界条件：Bearer token 前后空格会被裁剪")
        void trimsBearerTokenBeforeParsing() throws Exception {
            String token = jwtTokenProvider.generateAccessToken(7L, "ADMIN", Set.of("ADMIN"),
                    null, null, null, null, "tenant1", 1L, 0L);

            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER))
                    .thenReturn("Bearer   " + token + "  ");

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isInstanceOf(CurrentUserInfo.class);
            assertThat(((CurrentUserInfo) result).getAccountId()).isEqualTo(7L);
        }

        @Test
        @DisplayName("状态交互：resolveArgument 后 CurrentUserHolder.get() 返回同一用户信息")
        void setsCurrentUserHolder() throws Exception {
            String token = jwtTokenProvider.generateAccessToken(5L, "NURSE", Set.of("NURSE"),
                    null, 100L, null, null, "hospital-B", 2L, 1L);

            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer " + token);

            resolver.resolveArgument(null, null, webRequest, null);
            CurrentUserInfo holderInfo = CurrentUserHolder.get();
            assertThat(holderInfo).isNotNull();
            assertThat(holderInfo.getAccountId()).isEqualTo(5L);
            assertThat(holderInfo.getActiveRole()).isEqualTo("NURSE");
        }

        @Test
        @DisplayName("错误路径：无 Authorization header 返回 null")
        void returnsNullForNoHeader() throws Exception {
            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn(null);

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("错误路径：Authorization header 非 Bearer 前缀返回 null")
        void returnsNullForNonBearerHeader() throws Exception {
            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Basic abc123");

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("错误路径：无效 token 返回 null（不抛异常）")
        void returnsNullForInvalidToken() throws Exception {
            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer invalid.token.value");

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("错误路径：null NativeRequest 底层 request 返回 null")
        void returnsNullForNullNativeRequest() throws Exception {
            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(null);

            Object result = resolver.resolveArgument(null, null, webRequest, null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("错误路径：token 解析失败时不设置 CurrentUserHolder")
        void doesNotSetHolderForInvalidToken() throws Exception {
            NativeWebRequest webRequest = mock(NativeWebRequest.class);
            HttpServletRequest httpServletRequest = mock(HttpServletRequest.class);
            when(webRequest.getNativeRequest(HttpServletRequest.class)).thenReturn(httpServletRequest);
            when(httpServletRequest.getHeader(SecurityConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer invalid.token.value");

            resolver.resolveArgument(null, null, webRequest, null);
            assertThat(CurrentUserHolder.get()).isNull();
        }
    }

    @SuppressWarnings("unused")
    public void currentUserInfoParam(@CurrentUser CurrentUserInfo user) {}

    @SuppressWarnings("unused")
    public void nonAnnotatedParam(CurrentUserInfo user) {}

    @SuppressWarnings("unused")
    public void nonCurrentUserInfoParam(@CurrentUser String user) {}

    private MethodParameter getMethodParameter(String methodName, Class<?> paramType) throws NoSuchMethodException {
        return new MethodParameter(getClass().getMethod(methodName, paramType), 0);
    }
}
