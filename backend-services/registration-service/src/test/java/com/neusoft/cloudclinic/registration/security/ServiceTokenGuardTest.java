package com.neusoft.cloudclinic.registration.security;

import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceTokenGuardTest {

    @Test
    void requireScopeAcceptsExpectedAudienceAndScope() {
        ServiceTokenProvider provider = new ServiceTokenProvider(properties());
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);
        String token = provider.generateToken("billing-service", "registration-service",
                "registration.payment.apply", "trace-1", "default");

        var claims = guard.requireScope("Bearer " + token, "registration.payment.apply", "trace-1");

        assertThat(claims.getSubject()).isEqualTo("billing-service");
    }

    @Test
    void requireScopeRejectsMissingToken() {
        ServiceTokenGuard guard = new ServiceTokenGuard(new ServiceTokenProvider(properties()));

        assertThatThrownBy(() -> guard.requireScope(null, "registration.payment.apply", "trace-1"))
                .isInstanceOf(BusinessException.class);
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("registration-service-test-secret-at-least-32-bytes");
        properties.setIssuer("cloudclinic-service");
        properties.setTtlSeconds(300);
        return properties;
    }
}
