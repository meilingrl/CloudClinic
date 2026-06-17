package com.neusoft.cloudclinic.notification.ws;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class NotificationHandshakeInterceptor implements HandshakeInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String PROTOCOL_PREFIX = "bearer.";

    private final JwtTokenProvider jwtTokenProvider;

    public NotificationHandshakeInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
            WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = extractToken(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
        Claims claims = jwtTokenProvider.parseClaims(token);
        attributes.put(NotificationWebSocketHandler.USER_ATTRIBUTE, new CurrentUserInfo(
                jwtTokenProvider.getAccountId(claims),
                jwtTokenProvider.getActiveRole(claims),
                jwtTokenProvider.getRoles(claims),
                jwtTokenProvider.getPatientId(claims),
                jwtTokenProvider.getStaffId(claims),
                jwtTokenProvider.getDepartmentId(claims),
                jwtTokenProvider.getProfileId(claims),
                jwtTokenProvider.getTenant(claims),
                jwtTokenProvider.getPermissionsVersion(claims),
                jwtTokenProvider.getTokenVersion(claims)));
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
            WebSocketHandler wsHandler, Exception exception) {
    }

    private String extractToken(ServerHttpRequest request) {
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length()).trim();
        }
        String protocol = request.getHeaders().getFirst("Sec-WebSocket-Protocol");
        if (protocol != null) {
            for (String part : protocol.split(",")) {
                String trimmed = part.trim();
                if (trimmed.startsWith(PROTOCOL_PREFIX)) {
                    return trimmed.substring(PROTOCOL_PREFIX.length()).trim();
                }
            }
        }
        URI uri = request.getURI();
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("access_token");
    }
}
