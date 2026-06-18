package com.neusoft.cloudclinic.billing.security;

import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceTokenGuardTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());
    private final ServiceTokenGuard guard = new ServiceTokenGuard(provider);

    @Test
    void requireScopeAcceptsExpectedAudienceAndScope() {
        String token = provider.generateToken("registration-service", "billing-service",
                "billing.charge.create", "trace-1", "default");

        var claims = guard.requireScope(SecurityConstants.BEARER_PREFIX + token, "billing.charge.create", "trace-1");

        assertThat(claims.getSubject()).isEqualTo("registration-service");
    }

    @Test
    void requireScopeRejectsWrongScope() {
        String token = provider.generateToken("registration-service", "billing-service",
                "billing.payment.create", "trace-1", "default");

        assertThatThrownBy(() -> guard.requireScope(SecurityConstants.BEARER_PREFIX + token, "billing.charge.create", "trace-1")).isInstanceOf(BusinessException.class);
    }

    @Test
    void requireScopeRejectsMissingBearerToken() {
        assertThatThrownBy(() -> guard.requireScope("", "billing.charge.create", "trace-1"))
                .isInstanceOf(BusinessException.class);
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setIssuer("cloudclinic-service");
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        properties.setTtlSeconds(300);
        properties.setAllowedClockSkewSeconds(30);
        return properties;
    }
}
