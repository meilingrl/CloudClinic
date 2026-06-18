package com.neusoft.cloudclinic.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.gateway.auth.GatewayAuthVersionClient;
import com.neusoft.cloudclinic.gateway.filter.TraceIdWebFilter;
import java.net.URI;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.netty.DisposableServer;
import reactor.netty.http.client.HttpClient;
import reactor.netty.http.client.WebsocketClientSpec;
import reactor.netty.http.server.HttpServer;
import reactor.netty.http.server.WebsocketServerSpec;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ApiGatewayApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class NotificationWebSocketAuthTest {

    private static final BlockingQueue<HttpHeaders> DOWNSTREAM_HEADERS = new LinkedBlockingQueue<>();
    private static final String PROTOCOL_TOKEN = new JwtTokenProvider(jwtProperties()).generateAccessToken(
            44L, "DOCTOR", Set.of("DOCTOR"), null, null, null, null, "tenant-a", 6L, 2L);
    private static final DisposableServer DOWNSTREAM = HttpServer.create()
            .host("127.0.0.1")
            .port(0)
            .route(routes -> routes.ws(request -> true, (inbound, outbound) -> {
                HttpHeaders headers = new HttpHeaders();
                inbound.headers().forEach(entry -> headers.add(entry.getKey(), entry.getValue()));
                DOWNSTREAM_HEADERS.add(headers);
                return inbound.receive().then();
            }, WebsocketServerSpec.builder().protocols("bearer." + PROTOCOL_TOKEN).build()))
            .bindNow();

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private GatewayAuthVersionClient authVersionClient;

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void gatewayRoutes(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.gateway.server.webflux.routes[0].id", () -> "notification-websocket-test");
        registry.add("spring.cloud.gateway.server.webflux.routes[0].uri",
                () -> "ws://127.0.0.1:" + DOWNSTREAM.port());
        registry.add("spring.cloud.gateway.server.webflux.routes[0].predicates[0]", () -> "Path=/ws/notifications");
    }

    @AfterAll
    static void stopDownstream() {
        DOWNSTREAM.disposeNow();
    }

    @ParameterizedTest
    @EnumSource(TokenMode.class)
    @DisplayName("/ws/notifications 支持三种 token 入口并透传认证 header")
    void tokenEntrancesInjectDownstreamHeaders(TokenMode mode) throws Exception {
        when(authVersionClient.validate(any(), any())).thenReturn(Mono.empty());
        DOWNSTREAM_HEADERS.clear();
        String token = mode == TokenMode.PROTOCOL ? PROTOCOL_TOKEN : jwtTokenProvider.generateAccessToken(
                44L, "DOCTOR", Set.of("DOCTOR"), null, null, null, null, "tenant-a", 6L, 2L);
        HttpHeaders clientHeaders = headersFor(mode, token);
        clientHeaders.set(TraceIdWebFilter.TRACE_ID_HEADER, "trace-notification");
        URI uri = uriFor(mode, token);
        AtomicReference<HttpHeaders> forwardedRef = new AtomicReference<>();

        webSocketClient().execute(uri, clientHeaders, session -> Mono
                        .fromCallable(() -> DOWNSTREAM_HEADERS.poll(2, TimeUnit.SECONDS))
                        .subscribeOn(Schedulers.boundedElastic())
                        .switchIfEmpty(Mono.error(new AssertionError("downstream websocket was not reached")))
                        .doOnNext(forwardedRef::set)
                        .then(session.close()))
                .block(Duration.ofSeconds(5));

        HttpHeaders forwarded = forwardedRef.get();
        assertThat(forwarded.getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo("Bearer " + token);
        assertThat(forwarded.getFirst("X-Account-Id")).isEqualTo("44");
        assertThat(forwarded.getFirst("X-Active-Role")).isEqualTo("DOCTOR");
        assertThat(forwarded.getFirst("X-Tenant")).isEqualTo("tenant-a");
        assertThat(forwarded.getFirst("X-Permissions-Version")).isEqualTo("6");
        assertThat(forwarded.getFirst(TraceIdWebFilter.TRACE_ID_HEADER)).isEqualTo("trace-notification");
    }

    @Test
    @DisplayName("/ws/notifications 无 token 握手前拒绝")
    void missingTokenRejectedBeforeUpgrade() {
        webTestClient.get()
                .uri("/ws/notifications")
                .headers(this::webSocketUpgradeHeaders)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("/ws/notifications 无效 token 握手前拒绝")
    void invalidTokenRejectedBeforeUpgrade() {
        webTestClient.get()
                .uri("/ws/notifications")
                .headers(headers -> {
                    webSocketUpgradeHeaders(headers);
                    headers.setBearerAuth("invalid-token");
                })
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private URI uriFor(TokenMode mode, String token) {
        String base = "ws://localhost:" + port + "/ws/notifications";
        return mode == TokenMode.QUERY ? URI.create(base + "?access_token=" + token) : URI.create(base);
    }

    private HttpHeaders headersFor(TokenMode mode, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (mode == TokenMode.AUTHORIZATION) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    private ReactorNettyWebSocketClient webSocketClient() {
        return new ReactorNettyWebSocketClient(HttpClient.create(),
                () -> WebsocketClientSpec.builder().protocols("bearer." + PROTOCOL_TOKEN));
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

    private static JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        properties.setIssuer("cloudclinic");
        properties.setAccessTokenTtlSeconds(1800L);
        return properties;
    }
}
