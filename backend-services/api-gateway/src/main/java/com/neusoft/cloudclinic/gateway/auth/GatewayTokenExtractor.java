package com.neusoft.cloudclinic.gateway.auth;

import com.neusoft.cloudclinic.common.security.SecurityConstants;
import java.net.URI;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GatewayTokenExtractor {

    private static final String ACCESS_TOKEN_PARAM = "access_token";
    private static final String SEC_WEBSOCKET_PROTOCOL = "Sec-WebSocket-Protocol";
    private static final String BEARER_DOT_PREFIX = "bearer.";
    private static final String ACCESS_TOKEN_DOT_PREFIX = "access_token.";

    public Optional<String> extract(ServerHttpRequest request) {
        return extractFromAccessTokenQuery(request)
                .or(() -> extractFromAuthorization(request))
                .or(() -> extractFromWebSocketProtocol(request));
    }

    public Optional<String> extract(URI uri, HttpHeaders headers) {
        return extractFromAccessTokenQuery(uri)
                .or(() -> extractFromAuthorization(headers))
                .or(() -> extractFromWebSocketProtocol(headers));
    }

    public Optional<String> extractFromAccessTokenQuery(ServerHttpRequest request) {
        return normalizeToken(request.getQueryParams().getFirst(ACCESS_TOKEN_PARAM));
    }

    public Optional<String> extractFromAccessTokenQuery(URI uri) {
        return normalizeToken(UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst(ACCESS_TOKEN_PARAM));
    }

    public Optional<String> extractFromAuthorization(ServerHttpRequest request) {
        return extractFromAuthorization(request.getHeaders());
    }

    public Optional<String> extractFromAuthorization(HttpHeaders headers) {
        return normalizeBearer(headers.getFirst(HttpHeaders.AUTHORIZATION));
    }

    public Optional<String> extractFromWebSocketProtocol(ServerHttpRequest request) {
        return extractFromWebSocketProtocol(request.getHeaders());
    }

    public Optional<String> extractFromWebSocketProtocol(HttpHeaders headers) {
        return headers.getOrEmpty(SEC_WEBSOCKET_PROTOCOL)
                .stream()
                .flatMap(value -> Arrays.stream(value.split(",")))
                .map(String::trim)
                .map(this::normalizeProtocolValue)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();
    }

    public String toBearerValue(String token) {
        return SecurityConstants.BEARER_PREFIX + token;
    }

    private Optional<String> normalizeProtocolValue(String value) {
        if (value.regionMatches(true, 0, SecurityConstants.BEARER_PREFIX, 0,
                SecurityConstants.BEARER_PREFIX.length())) {
            return normalizeBearer(value);
        }
        String lowerValue = value.toLowerCase();
        if (lowerValue.startsWith(BEARER_DOT_PREFIX)) {
            return normalizeToken(value.substring(BEARER_DOT_PREFIX.length()));
        }
        if (lowerValue.startsWith(ACCESS_TOKEN_DOT_PREFIX)) {
            return normalizeToken(value.substring(ACCESS_TOKEN_DOT_PREFIX.length()));
        }
        return normalizeToken(value);
    }

    private Optional<String> normalizeBearer(String value) {
        if (value == null || !value.regionMatches(true, 0, SecurityConstants.BEARER_PREFIX, 0,
                SecurityConstants.BEARER_PREFIX.length())) {
            return Optional.empty();
        }
        return normalizeToken(value.substring(SecurityConstants.BEARER_PREFIX_LENGTH));
    }

    private Optional<String> normalizeToken(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String token = value.trim();
        return token.isBlank() ? Optional.empty() : Optional.of(token);
    }
}
