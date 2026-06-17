package com.neusoft.cloudclinic.gateway.ws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.gateway.auth.GatewayJwtVerifier;
import com.neusoft.cloudclinic.gateway.auth.GatewayTokenExtractor;
import java.net.URI;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.socket.HandshakeInfo;
import org.springframework.web.reactive.socket.WebSocketSession;

class SessionControlHandshakeAuthenticatorTest {

    private final JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(jwtProperties());
    private final SessionControlHandshakeAuthenticator authenticator = new SessionControlHandshakeAuthenticator(
            new GatewayTokenExtractor(),
            new GatewayJwtVerifier(jwtTokenProvider));

    @Test
    @DisplayName("从 HandshakeInfo URI/header 重新提取 token、clientSessionId 和 traceId")
    void authenticatesFromHandshakeUriAndHeaders() {
        String token = jwtTokenProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 3L, 4L);
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Trace-Id", "trace-1");
        HandshakeInfo handshakeInfo = new HandshakeInfo(
                URI.create("ws://localhost/ws/session-control?access_token=" + token + "&clientSessionId=client-1"),
                headers,
                reactor.core.publisher.Mono.empty(),
                null);
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getHandshakeInfo()).thenReturn(handshakeInfo);

        SessionControlHandshakeContext context = authenticator.authenticate(session);

        assertThat(context.claims().accountId()).isEqualTo(1L);
        assertThat(context.rawToken()).isEqualTo(token);
        assertThat(context.clientSessionId()).isEqualTo("client-1");
        assertThat(context.traceId()).isEqualTo("trace-1");
    }

    @Test
    @DisplayName("缺失 clientSessionId/traceId 时生成兜底值")
    void fallbackIds() {
        assertThat(authenticator.resolveClientSessionId(URI.create("ws://localhost/ws/session-control"))).isNotBlank();
        assertThat(authenticator.resolveTraceId(new HttpHeaders())).isNotBlank();
    }

    private JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        properties.setIssuer("cloudclinic");
        properties.setAccessTokenTtlSeconds(1800L);
        return properties;
    }
}
