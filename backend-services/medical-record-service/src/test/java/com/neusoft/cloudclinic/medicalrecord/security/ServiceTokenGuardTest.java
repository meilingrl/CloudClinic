package com.neusoft.cloudclinic.medicalrecord.security;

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
    void requireScopeAcceptsMedicalRecordApplyScope() {
        String token = provider.generateToken("ai-service", "medical-record-service",
                "medical-record.draft.ai-final.write", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token,
                "medical-record.draft.ai-final.write").getSubject()).isEqualTo("ai-service");
    }

    @Test
    void requireScopeRejectsWrongAudience() {
        String token = provider.generateToken("ai-service", "ai-service",
                "medical-record.draft.ai-final.write", "trace-1", "tenant-a");

        assertThatThrownBy(() -> guard.requireScope("Bearer " + token,
                "medical-record.draft.ai-final.write")).isInstanceOf(BusinessException.class);
    }

    @Test
    void jwtFilterSkipsInternalAndDocumentationPaths() {
        MedicalRecordJwtAuthenticationFilter filter = new MedicalRecordJwtAuthenticationFilter(
                new com.neusoft.cloudclinic.common.security.JwtTokenProvider(jwtProperties()), new ObjectMapper());
        assertThat(filter.shouldNotFilter(request("/api/internal/medical-record/ai-final"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/actuator/health"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/medical-record/list"))).isFalse();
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
