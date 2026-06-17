package com.neusoft.cloudclinic.pharmacy.security;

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
    void requireScopeAcceptsPharmacyApplyScope() {
        String token = provider.generateToken("prescription-service", "pharmacy-service",
                "pharmacy.prescription-paid.apply", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token,
                "pharmacy.prescription-paid.apply").getSubject()).isEqualTo("prescription-service");
    }

    @Test
    void requireScopeRejectsWrongAudience() {
        String token = provider.generateToken("prescription-service", "prescription-service",
                "pharmacy.prescription-paid.apply", "trace-1", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token,
                "pharmacy.prescription-paid.apply")).isInstanceOf(BusinessException.class);
    }

    @Test
    void jwtFilterSkipsInternalAndDocumentationPaths() {
        PharmacyJwtAuthenticationFilter filter = new PharmacyJwtAuthenticationFilter(
                new com.neusoft.cloudclinic.common.security.JwtTokenProvider(jwtProperties()), new ObjectMapper());
        assertThat(filter.shouldNotFilter(request("/api/internal/pharmacy/prescription-paid-events"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/pharmacy/dispense-orders"))).isFalse();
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
