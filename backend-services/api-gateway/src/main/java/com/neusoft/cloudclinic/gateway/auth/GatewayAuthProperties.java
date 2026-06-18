package com.neusoft.cloudclinic.gateway.auth;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.gateway.auth")
public class GatewayAuthProperties {

    private List<String> publicPaths = new ArrayList<>(List.of(
            "/actuator/health",
            "/doc.html",
            "/swagger-ui/**",
            "/webjars/**",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/patient/login",
            "/api/patient/register"));
    private String streamEventsPattern = "/api/ai/stream-sessions/{id}/events";
    private String streamAccessTokenParam = "streamAccessToken";
    private String notificationWebSocketPath = "/ws/notifications";
    private String sessionControlWebSocketPath = "/ws/session-control";

    public List<String> getPublicPaths() {
        return publicPaths;
    }

    public void setPublicPaths(List<String> publicPaths) {
        this.publicPaths = publicPaths;
    }

    public String getStreamEventsPattern() {
        return streamEventsPattern;
    }

    public void setStreamEventsPattern(String streamEventsPattern) {
        this.streamEventsPattern = streamEventsPattern;
    }

    public String getStreamAccessTokenParam() {
        return streamAccessTokenParam;
    }

    public void setStreamAccessTokenParam(String streamAccessTokenParam) {
        this.streamAccessTokenParam = streamAccessTokenParam;
    }

    public String getNotificationWebSocketPath() {
        return notificationWebSocketPath;
    }

    public void setNotificationWebSocketPath(String notificationWebSocketPath) {
        this.notificationWebSocketPath = notificationWebSocketPath;
    }

    public String getSessionControlWebSocketPath() {
        return sessionControlWebSocketPath;
    }

    public void setSessionControlWebSocketPath(String sessionControlWebSocketPath) {
        this.sessionControlWebSocketPath = sessionControlWebSocketPath;
    }
}
