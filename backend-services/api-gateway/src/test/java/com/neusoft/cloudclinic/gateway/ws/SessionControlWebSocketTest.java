package com.neusoft.cloudclinic.gateway.ws;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.gateway.ApiGatewayApplication;
import com.neusoft.cloudclinic.gateway.auth.GatewayJwtVerifier;
import com.neusoft.cloudclinic.gateway.auth.GatewayTokenExtractor;
import com.neusoft.cloudclinic.gateway.filter.TraceIdWebFilter;
import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.publisher.Mono;

@SpringBootTest(classes = {ApiGatewayApplication.class, SessionControlWebSocketTest.SecondaryAuthConfig.class},
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class SessionControlWebSocketTest {

    private static final AtomicBoolean FAIL_SECONDARY_AUTHENTICATION = new AtomicBoolean(false);

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private SessionControlSessionRegistry registry;

    @Autowired
    private WebTestClient webTestClient;

    @LocalServerPort
    private int port;

    @ParameterizedTest
    @EnumSource(TokenMode.class)
    @DisplayName("/ws/session-control 支持三种 token 入口并在 handler 中注册/注销")
    void tokenEntrancesRegisterAndUnregister(TokenMode mode) {
        String token = tokenFor(51L);
        String clientSessionId = "client-" + mode.name().toLowerCase();
        HttpHeaders headers = headersFor(mode, token);
        headers.set(TraceIdWebFilter.TRACE_ID_HEADER, "trace-" + mode.name().toLowerCase());
        URI uri = uriFor(mode, token, clientSessionId);

        new ReactorNettyWebSocketClient().execute(uri, headers, session -> session
                .send(Mono.just(session.textMessage("{\"type\":\"PING\",\"messageId\":\"m1\"}")))
                .then(waitForRegistration(51L, clientSessionId, "trace-" + mode.name().toLowerCase()))
                .thenMany(session.receive().next())
                .doOnNext(message -> assertThat(message.getPayloadAsText()).contains("\"type\":\"PONG\""))
                .then())
                .block(Duration.ofSeconds(5));

        waitForUnregistration(51L, clientSessionId);
    }

    @Test
    @DisplayName("handler 从 HandshakeInfo URI/header 二次读取认证上下文")
    void handlerReadsAuthenticationContextFromHandshakeInfo() {
        String token = tokenFor(54L);
        String clientSessionId = "handshake-info-client";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.set(TraceIdWebFilter.TRACE_ID_HEADER, "trace-handshake-info");
        URI uri = uriFor(TokenMode.AUTHORIZATION, token, clientSessionId);

        new ReactorNettyWebSocketClient().execute(uri, headers, session -> session
                .send(Mono.just(session.textMessage("{\"type\":\"PING\",\"messageId\":\"m1\"}")))
                .then(waitForRegistration(54L, clientSessionId, "trace-handshake-info"))
                .thenMany(session.receive().next())
                .doOnNext(message -> assertThat(message.getPayloadAsText()).contains("\"type\":\"PONG\""))
                .then())
                .block(Duration.ofSeconds(5));

        waitForUnregistration(54L, clientSessionId);
    }

    @Test
    @DisplayName("/ws/session-control WebSocket ping frame 返回 pong frame")
    void pingFrameReturnsPongFrame() {
        String token = tokenFor(52L);
        URI uri = uriFor(TokenMode.QUERY, token, "ping-frame-client");

        new ReactorNettyWebSocketClient().execute(uri, new HttpHeaders(), session -> session
                .send(Mono.just(session.pingMessage(factory -> factory.wrap(new byte[] {1, 2, 3}))))
                .thenMany(session.receive().next())
                .doOnNext(message -> assertThat(message.getType()).isEqualTo(WebSocketMessage.Type.PONG))
                .then())
                .block(Duration.ofSeconds(5));

        waitForUnregistration(52L, "ping-frame-client");
    }

    @Test
    @DisplayName("/ws/session-control 无 token 握手前拒绝")
    void missingTokenRejectedBeforeUpgrade() {
        webTestClient.get()
                .uri("/ws/session-control")
                .headers(this::webSocketUpgradeHeaders)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("handler 二次校验失败时关闭连接且不注册")
    void secondaryAuthenticationFailureDoesNotRegister() {
        FAIL_SECONDARY_AUTHENTICATION.set(true);
        try {
            String token = tokenFor(53L);
            new ReactorNettyWebSocketClient().execute(uriFor(TokenMode.QUERY, token, "secondary-fail"),
                    new HttpHeaders(), session -> session.receive().then())
                    .block(Duration.ofSeconds(5));
        } finally {
            FAIL_SECONDARY_AUTHENTICATION.set(false);
        }

        assertThat(registry.find(53L, "secondary-fail")).isEmpty();
        assertThat(registry.size()).isZero();
    }

    private String tokenFor(Long accountId) {
        return jwtTokenProvider.generateAccessToken(accountId, "DOCTOR", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 2L, 1L);
    }

    private URI uriFor(TokenMode mode, String token, String clientSessionId) {
        String base = "ws://localhost:" + port + "/ws/session-control";
        String clientSessionQuery = "clientSessionId=" + clientSessionId;
        if (mode == TokenMode.QUERY) {
            return URI.create(base + "?access_token=" + token + "&" + clientSessionQuery);
        }
        return URI.create(base + "?" + clientSessionQuery);
    }

    private HttpHeaders headersFor(TokenMode mode, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (mode == TokenMode.AUTHORIZATION) {
            headers.setBearerAuth(token);
        }
        if (mode == TokenMode.PROTOCOL) {
            headers.add("Sec-WebSocket-Protocol", "bearer." + token);
        }
        return headers;
    }

    private Mono<Void> waitForRegistration(Long accountId, String clientSessionId, String expectedTraceId) {
        return Mono.defer(() -> {
            Optional<SessionControlSession> stored = registry.find(accountId, clientSessionId);
            if (stored.isPresent()) {
                assertThat(stored.get().traceId()).isEqualTo(expectedTraceId);
                return Mono.empty();
            }
            return Mono.delay(Duration.ofMillis(10)).then(waitForRegistration(accountId, clientSessionId, expectedTraceId));
        }).timeout(Duration.ofSeconds(2));
    }

    private void waitForUnregistration(Long accountId, String clientSessionId) {
        long deadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
        while (System.nanoTime() < deadline) {
            if (registry.find(accountId, clientSessionId).isEmpty()) {
                return;
            }
            try {
                Thread.sleep(10L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new AssertionError("interrupted while waiting for session unregister", ex);
            }
        }
        assertThat(registry.find(accountId, clientSessionId)).isEmpty();
    }

    private void webSocketUpgradeHeaders(HttpHeaders headers) {
        headers.set(HttpHeaders.CONNECTION, "Upgrade");
        headers.set(HttpHeaders.UPGRADE, "websocket");
        headers.set("Sec-WebSocket-Version", "13");
        headers.set("Sec-WebSocket-Key", "MDEyMzQ1Njc4OWFiY2RlZg==");
    }

    private enum TokenMode {
        QUERY,
        AUTHORIZATION,
        PROTOCOL
    }

    @TestConfiguration
    static class SecondaryAuthConfig {

        @Bean
        @Primary
        SessionControlHandshakeAuthenticator sessionControlHandshakeAuthenticator(GatewayTokenExtractor tokenExtractor,
                GatewayJwtVerifier jwtVerifier) {
            SessionControlHandshakeAuthenticator delegate =
                    new SessionControlHandshakeAuthenticator(tokenExtractor, jwtVerifier);
            return new SessionControlHandshakeAuthenticator(tokenExtractor, jwtVerifier) {
                @Override
                public SessionControlHandshakeContext authenticate(
                        org.springframework.web.reactive.socket.WebSocketSession session) {
                    if (FAIL_SECONDARY_AUTHENTICATION.get()) {
                        throw new IllegalStateException("forced secondary authentication failure");
                    }
                    return delegate.authenticate(session);
                }
            };
        }
    }
}
