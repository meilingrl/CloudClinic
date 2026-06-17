package com.neusoft.cloudclinic.gateway.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

class GatewayTokenExtractorTest {

    private final GatewayTokenExtractor extractor = new GatewayTokenExtractor();

    @Test
    @DisplayName("extract 按 query、Authorization、Sec-WebSocket-Protocol 优先级提取 token")
    void extractPrefersQueryThenAuthorizationThenProtocol() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/ws/session-control?access_token=query-token")
                .header(HttpHeaders.AUTHORIZATION, "Bearer header-token")
                .header("Sec-WebSocket-Protocol", "bearer.protocol-token")
                .build();

        assertThat(extractor.extract(request)).contains("query-token");
    }

    @Test
    @DisplayName("Authorization 仅接受 Bearer token 并去除首尾空白")
    void authorizationRequiresBearerAndTrimsToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer   header-token  ");

        assertThat(extractor.extractFromAuthorization(headers)).contains("header-token");

        headers.set(HttpHeaders.AUTHORIZATION, "Basic header-token");
        assertThat(extractor.extractFromAuthorization(headers)).isEmpty();
    }

    @Test
    @DisplayName("Sec-WebSocket-Protocol 支持 Bearer、bearer.、access_token. 与原始 JWT 形式")
    void websocketProtocolSupportsConfiguredTokenForms() {
        assertThat(protocolToken("Bearer bearer-token")).contains("bearer-token");
        assertThat(protocolToken("bearer.dot-token")).contains("dot-token");
        assertThat(protocolToken("access_token.query-style-token")).contains("query-style-token");
        assertThat(protocolToken("raw.jwt.token")).contains("raw.jwt.token");
    }

    @Test
    @DisplayName("URI/header 重载同样按 query 优先")
    void uriAndHeadersExtractionPrefersQueryToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("header-token");

        assertThat(extractor.extract(URI.create("ws://localhost/ws/session-control?access_token=query-token"),
                headers)).contains("query-token");
    }

    @Test
    @DisplayName("空白 token 返回 empty，toBearerValue 生成下游 Bearer 值")
    void blankTokensAreEmptyAndBearerValueIsGenerated() {
        MockServerHttpRequest request = MockServerHttpRequest.get("ws://localhost/ws/session-control")
                .queryParam("access_token", "  ")
                .build();

        assertThat(extractor.extractFromAccessTokenQuery(request)).isEmpty();
        assertThat(extractor.toBearerValue("token-1")).isEqualTo("Bearer token-1");
    }

    private java.util.Optional<String> protocolToken(String value) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Sec-WebSocket-Protocol", value);
        return extractor.extractFromWebSocketProtocol(headers);
    }
}
