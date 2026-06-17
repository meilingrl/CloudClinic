package com.neusoft.cloudclinic.outpatient.security;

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
    void requireScopeAcceptsOutpatientApplyScope() {
        String token = provider.generateToken("registration-service", "outpatient-service",
                "outpatient.visit.apply-registration-paid", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token,
                "outpatient.visit.apply-registration-paid").getSubject()).isEqualTo("registration-service");
    }

    @Test
    void requireScopeRejectsWrongAudience() {
        String token = provider.generateToken("registration-service", "billing-service",
                "outpatient.visit.apply-registration-paid", "trace-1", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token,
                "outpatient.visit.apply-registration-paid")).isInstanceOf(BusinessException.class);
    }

    @Test
    void jwtFilterSkipsInternalAndDocumentationPaths() {
        OutpatientJwtAuthenticationFilter filter = new OutpatientJwtAuthenticationFilter(
                new com.neusoft.cloudclinic.common.security.JwtTokenProvider(jwtProperties()), new ObjectMapper());
        assertThat(filter.shouldNotFilter(request("/api/internal/outpatient/registration-paid-events"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/outpatient/visit-cases/1"))).isFalse();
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
