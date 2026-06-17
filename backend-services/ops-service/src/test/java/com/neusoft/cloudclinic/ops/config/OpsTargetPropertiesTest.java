package com.neusoft.cloudclinic.ops.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.util.Map;

class OpsTargetPropertiesTest {

    @Test
    void bindsServiceListAndDefaultsOpsBasePath() {
        MapConfigurationPropertySource source = new MapConfigurationPropertySource(Map.of(
                "cloudclinic.ops.targets[0].service-name", "billing-service",
                "cloudclinic.ops.targets[0].base-url", "http://billing-service:8109",
                "cloudclinic.ops.targets[1].service-name", "auth-service",
                "cloudclinic.ops.targets[1].base-url", "http://auth-service:8101",
                "cloudclinic.ops.targets[1].ops-base-path", "/api/internal/auth/ops",
                "cloudclinic.ops.targets[1].enabled", "false"));

        OpsTargetProperties properties = new Binder(source)
                .bind("cloudclinic.ops", Bindable.of(OpsTargetProperties.class))
                .get();

        assertThat(properties.getTargets()).hasSize(2);
        assertThat(properties.getTargets().get(0).getOpsBasePath()).isEqualTo("/api/internal/billing/ops");
        assertThat(properties.getTargets().get(1).getOpsBasePath()).isEqualTo("/api/internal/auth/ops");
        assertThat(properties.getTargets().get(1).isEnabled()).isFalse();
    }
}
