package com.neusoft.cloudclinic.notification.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.Test;

class ServiceTokenGuardTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());
    private final ServiceTokenGuard guard = new ServiceTokenGuard(provider);

    @Test
    void requireScopeAcceptsNotificationPublishScope() {
        String token = provider.generateToken("billing-service", "notification-service",
                "notification.publish", "trace-1", "tenant-a");

        assertThat(guard.requireScope("Bearer " + token, "notification.publish", "trace-1").getSubject())
                .isEqualTo("billing-service");
    }

    @Test
    void requireScopeRejectsMissingBearer() {
        assertThatThrownBy(() -> guard.requireScope(null, "notification.publish", "trace-1"))
                .isInstanceOf(BusinessException.class);
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setIssuer("cloudclinic-service");
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        properties.setTtlSeconds(300L);
        return properties;
    }
}
