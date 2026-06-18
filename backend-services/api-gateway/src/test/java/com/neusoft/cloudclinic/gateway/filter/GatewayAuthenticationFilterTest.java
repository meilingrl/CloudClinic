package com.neusoft.cloudclinic.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.config.JacksonConfig;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.gateway.auth.GatewayAuthVersionClient;
import com.neusoft.cloudclinic.gateway.auth.GatewayAuthProperties;
import com.neusoft.cloudclinic.gateway.auth.GatewayJwtVerifier;
import com.neusoft.cloudclinic.gateway.auth.GatewayTokenExtractor;
import com.neusoft.cloudclinic.gateway.support.GatewayErrorWriter;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GatewayAuthenticationFilterTest {

    private final JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(jwtProperties());
    private final GatewayTokenExtractor tokenExtractor = new GatewayTokenExtractor();
    private final GatewayAuthVersionClient authVersionClient = mock(GatewayAuthVersionClient.class);
    private final GatewayAuthenticationFilter filter = new GatewayAuthenticationFilter(
            new GatewayAuthProperties(),
            tokenExtractor,
            new GatewayJwtVerifier(jwtTokenProvider),
            authVersionClient,
            new GatewayErrorWriter(new JacksonConfig().objectMapper()));

    GatewayAuthenticationFilterTest() {
        when(authVersionClient.validate(any(), any())).thenReturn(Mono.empty());
    }

    @Test
    @DisplayName("公开路径放行")
    void publicPathBypassesAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/auth/login"));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isTrue();
        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    @Test
    @DisplayName("患者兼容登录公开路径放行")
    void patientLoginBypassesAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/patient/login"));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isTrue();
        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    @Test
    @DisplayName("患者兼容注册公开路径放行")
    void patientRegisterBypassesAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/patient/register"));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isTrue();
        assertThat(exchange.getResponse().getStatusCode()).isNull();
    }

    @Test
    @DisplayName("患者资料接口匿名访问仍返回 401")
    void patientInfoStillRequiresAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/patient/info"));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isFalse();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("默认公开路径包含患者兼容入口")
    void defaultPublicPathsContainPatientCompatEntrypoints() {
        assertThat(new GatewayAuthProperties().getPublicPaths())
                .contains("/api/patient/login", "/api/patient/register");
    }

    @Test
    @DisplayName("SSE events 特例 GET 请求无 Authorization 也放行")
    void sseBypassesAuthentication() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/ai/stream-sessions/s1/events?streamAccessToken=abc"));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isTrue();
    }

    @Test
    @DisplayName("/api/** 无 token 返回 401")
    void missingTokenRejected() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/patient/me"));

        filter.filter(exchange, serverWebExchange -> reactor.core.publisher.Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("有效 token 注入下游账号 header")
    void validTokenInjectsHeaders() {
        String token = jwtTokenProvider.generateAccessToken(12L, "DOCTOR", Set.of("DOCTOR"),
                null, 20L, 30L, 40L, "tenant-a", 7L, 2L);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/patient/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("X-Trace-Id", "trace-1"));
        new TraceIdWebFilter().filter(exchange, serverWebExchange -> reactor.core.publisher.Mono.empty()).block();
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();

        filter.filter(exchange, serverWebExchange -> {
            captured.set(serverWebExchange);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(captured.get().getRequest().getHeaders().getFirst("X-Account-Id")).isEqualTo("12");
        assertThat(captured.get().getRequest().getHeaders().getFirst("X-Active-Role")).isEqualTo("DOCTOR");
        assertThat(captured.get().getRequest().getHeaders().getFirst("X-Tenant")).isEqualTo("tenant-a");
        assertThat(captured.get().getRequest().getHeaders().getFirst("X-Permissions-Version")).isEqualTo("7");
        verify(authVersionClient).validate(any(), eq("trace-1"));
    }

    @Test
    @DisplayName("auth-service 判定旧 permissionsVersion 时网关拒绝 token")
    void stalePermissionsVersionRejectedByAuthVersionClient() {
        String token = jwtTokenProvider.generateAccessToken(12L, "DOCTOR", Set.of("DOCTOR"),
                null, 20L, 30L, 40L, "tenant-a", 6L, 2L);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/patient/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("X-Trace-Id", "trace-stale"));
        new TraceIdWebFilter().filter(exchange, serverWebExchange -> reactor.core.publisher.Mono.empty()).block();
        when(authVersionClient.validate(any(), eq("trace-stale")))
                .thenReturn(Mono.error(new BusinessException(ErrorCode.PERMISSION_VERSION_EXPIRED)));
        AtomicBoolean called = new AtomicBoolean(false);

        filter.filter(exchange, serverWebExchange -> {
            called.set(true);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(called).isFalse();
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("/ws/notifications 支持 Sec-WebSocket-Protocol token")
    void notificationWebSocketAcceptsProtocolToken() {
        String token = jwtTokenProvider.generateAccessToken(12L, "DOCTOR", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 1L, 0L);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/ws/notifications")
                .header("Sec-WebSocket-Protocol", "bearer." + token));
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();

        filter.filter(exchange, serverWebExchange -> {
            captured.set(serverWebExchange);
            return reactor.core.publisher.Mono.empty();
        }).block();

        assertThat(captured.get().getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .isEqualTo("Bearer " + token);
    }

    private JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        properties.setIssuer("cloudclinic");
        properties.setAccessTokenTtlSeconds(1800L);
        return properties;
    }
}
