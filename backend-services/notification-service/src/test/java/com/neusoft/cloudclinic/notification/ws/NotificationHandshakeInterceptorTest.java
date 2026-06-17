package com.neusoft.cloudclinic.notification.ws;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import org.springframework.web.socket.server.support.OriginHandshakeInterceptor;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;

class NotificationHandshakeInterceptorTest {

    private final JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(jwtProperties());
    private final NotificationHandshakeInterceptor interceptor = new NotificationHandshakeInterceptor(jwtTokenProvider);

    @Test
    void beforeHandshakeAcceptsQueryTokenAndBuildsCurrentUser() {
        String token = jwtTokenProvider.generateAccessToken(44L, "DOCTOR", Set.of("DOCTOR"),
                null, 9L, 3L, null, "tenant-a", 6L, 2L);
        MockHttpServletRequest servletRequest = new MockHttpServletRequest("GET", "/ws/notifications");
        servletRequest.setQueryString("access_token=" + token);
        servletRequest.setRequestURI("/ws/notifications");
        servletRequest.setServerName("localhost");
        servletRequest.setServerPort(8113);
        ServletServerHttpRequest request = new ServletServerHttpRequest(servletRequest);
        ServletServerHttpResponse response = new ServletServerHttpResponse(new MockHttpServletResponse());
        Map<String, Object> attributes = new HashMap<>();

        boolean accepted = interceptor.beforeHandshake(request, response, mockHandler(), attributes);

        assertThat(accepted).isTrue();
        CurrentUserInfo user = (CurrentUserInfo) attributes.get(NotificationWebSocketHandler.USER_ATTRIBUTE);
        assertThat(user.getAccountId()).isEqualTo(44L);
        assertThat(user.getDepartmentId()).isEqualTo(3L);
        assertThat(user.getRoles()).containsExactly("DOCTOR");
    }

    @Test
    void beforeHandshakeRejectsInvalidToken() {
        MockHttpServletRequest servletRequest = new MockHttpServletRequest("GET", "/ws/notifications");
        servletRequest.addHeader(HttpHeaders.AUTHORIZATION, "Bearer invalid");
        ServletServerHttpRequest request = new ServletServerHttpRequest(servletRequest);
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();
        ServletServerHttpResponse response = new ServletServerHttpResponse(servletResponse);

        boolean accepted = interceptor.beforeHandshake(request, response, mockHandler(), new HashMap<>());

        assertThat(accepted).isFalse();
        assertThat(servletResponse.getStatus()).isEqualTo(401);
    }

    private WebSocketHandler mockHandler() {
        return mock(org.springframework.web.socket.WebSocketHandler.class);
    }

    private static <T> T mock(Class<T> type) {
        return org.mockito.Mockito.mock(type);
    }

    private JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("cloudclinic-jwt-signing-secret-must-be-at-least-32-bytes");
        properties.setIssuer("cloudclinic");
        properties.setAccessTokenTtlSeconds(1800L);
        return properties;
    }
}
