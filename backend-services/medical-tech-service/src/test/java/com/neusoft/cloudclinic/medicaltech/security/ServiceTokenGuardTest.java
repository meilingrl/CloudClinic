package com.neusoft.cloudclinic.medicaltech.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ServiceTokenGuardTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());
    private final ServiceTokenGuard guard = new ServiceTokenGuard(provider);

    @Test
    void requireScopeAcceptsMedicalTechApplyScope() {
        String token = provider.generateToken("billing-service", "medical-tech-service",
                "medical-tech.task.apply-payment-succeeded", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token,
                "medical-tech.task.apply-payment-succeeded").getSubject()).isEqualTo("billing-service");
    }

    @Test
    void requireScopeRejectsWrongAudience() {
        String token = provider.generateToken("billing-service", "billing-service",
                "medical-tech.task.apply-payment-succeeded", "trace-1", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token,
                "medical-tech.task.apply-payment-succeeded")).isInstanceOf(BusinessException.class);
    }

    @Test
    void jwtFilterSkipsInternalAndDocumentationPaths() {
        MedicalTechJwtAuthenticationFilter filter = new MedicalTechJwtAuthenticationFilter(
                new com.neusoft.cloudclinic.common.security.JwtTokenProvider(jwtProperties()), new ObjectMapper());
        assertThat(filter.shouldNotFilter(request("/api/internal/medical-tech/payment-succeeded-events"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/medical-tech/tasks/1"))).isFalse();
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

    private com.neusoft.cloudclinic.common.security.JwtProperties jwtProperties() {
        com.neusoft.cloudclinic.common.security.JwtProperties properties =
                new com.neusoft.cloudclinic.common.security.JwtProperties();
        properties.setIssuer("cloudclinic");
        properties.setSigningSecret("cloudclinic-jwt-signing-secret-must-be-at-least-32-bytes");
        return properties;
    }
}
