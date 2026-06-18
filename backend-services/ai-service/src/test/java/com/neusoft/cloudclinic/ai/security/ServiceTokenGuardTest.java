package com.neusoft.cloudclinic.ai.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ServiceTokenGuardTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());
    private final ServiceTokenGuard guard = new ServiceTokenGuard(provider);

    @Test
    void requireScopeAcceptsAiSceneScope() {
        String token = provider.generateToken("patient-service", "ai-service",
                "ai.scene.invoke", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token, "ai.scene.invoke", "trace-1").getSubject())
                .isEqualTo("patient-service");
    }

    @Test
    void requireScopeAcceptsKnowledgeManagementScope() {
        String token = provider.generateToken("ops-service", "ai-service",
                "ai.knowledge.manage", "trace-2", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token, "ai.knowledge.manage", "trace-2").getSubject())
                .isEqualTo("ops-service");
    }

    @Test
    void requireScopeRejectsTraceIdMismatch() {
        String token = provider.generateToken("patient-service", "ai-service",
                "ai.scene.invoke", "trace-token", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token, "ai.scene.invoke", "trace-header"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void requireScopeRejectsWrongAudience() {
        String token = provider.generateToken("patient-service", "patient-service",
                "ai.scene.invoke", "trace-1", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token, "ai.scene.invoke", "trace-1"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void jwtFilterSkipsInternalAndDocumentationPaths() {
        AiJwtAuthenticationFilter filter = new AiJwtAuthenticationFilter(
                new com.neusoft.cloudclinic.common.security.JwtTokenProvider(jwtProperties()), new ObjectMapper());

        assertThat(filter.shouldNotFilter(request("/api/internal/ai/scenes/invoke"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/ai/scenes/invoke"))).isFalse();
    }

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        return request;
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setIssuer("cloudclinic-service");
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        properties.setTtlSeconds(300L);
        return properties;
    }

    private JwtProperties jwtProperties() {
        JwtProperties properties = new JwtProperties();
        properties.setIssuer("cloudclinic");
        properties.setSigningSecret("cloudclinic-jwt-signing-secret-must-be-at-least-32-bytes");
        return properties;
    }
}
