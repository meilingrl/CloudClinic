package com.neusoft.cloudclinic.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.gateway.filter.TraceIdWebFilter;
import com.neusoft.cloudclinic.gateway.ws.SessionControlSessionRegistry;
import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.publisher.Mono;

@SpringBootTest(classes = ApiGatewayApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class TraceIdLocalEndpointIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private SessionControlSessionRegistry registry;

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("本地 HTTP 入口均写出 X-Trace-Id")
    void localHttpEndpointsReceiveTraceId() {
        assertTraceHeader("/doc.html");
        assertTraceHeader("/v3/api-docs");
        assertTraceHeader("/actuator/health");
        webTestClient.get()
                .uri("/ws/session-control")
                .exchange()
                .expectStatus().is4xxClientError()
                .expectHeader().exists(TraceIdWebFilter.TRACE_ID_HEADER);
    }

    @Test
    @DisplayName("session-control 握手 header 中的 traceId 进入本地 registry")
    void sessionControlRegistryRecordsHandshakeTraceId() {
        String token = tokenFor(72L);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        headers.set(TraceIdWebFilter.TRACE_ID_HEADER, "trace-local-ws");
        URI uri = URI.create("ws://localhost:" + port + "/ws/session-control?clientSessionId=trace-client");

        new ReactorNettyWebSocketClient().execute(uri, headers, session -> session
                .send(Mono.just(session.textMessage("{\"type\":\"PING\",\"messageId\":\"trace\"}")))
                .then(waitForRegistration())
                .thenMany(session.receive().next())
                .then())
                .block(Duration.ofSeconds(5));

        waitForUnregistration();
    }

    private void assertTraceHeader(String uri) {
        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectHeader().exists(TraceIdWebFilter.TRACE_ID_HEADER);
    }

    private String tokenFor(Long accountId) {
        return jwtTokenProvider.generateAccessToken(accountId, "DOCTOR", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 1L, 1L);
    }

    private Mono<Void> waitForRegistration() {
        return Mono.defer(() -> {
            Optional<com.neusoft.cloudclinic.gateway.ws.SessionControlSession> stored =
                    registry.find(72L, "trace-client");
            if (stored.isPresent()) {
                assertThat(stored.get().traceId()).isEqualTo("trace-local-ws");
                return Mono.empty();
            }
            return Mono.delay(Duration.ofMillis(10)).then(waitForRegistration());
        }).timeout(Duration.ofSeconds(2));
    }

    private void waitForUnregistration() {
        long deadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
        while (System.nanoTime() < deadline) {
            if (registry.find(72L, "trace-client").isEmpty()) {
                return;
            }
            try {
                Thread.sleep(10L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new AssertionError("interrupted while waiting for session unregister", ex);
            }
        }
        assertThat(registry.find(72L, "trace-client")).isEmpty();
    }
}
