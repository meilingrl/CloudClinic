package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

class SecurityAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SecurityAutoConfiguration.class))
            .withPropertyValues(
                    "cloudclinic.jwt.signing-secret=default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256",
                    "cloudclinic.service-token.secret=default-dev-service-token-secret-key-at-least-256-bits-long");

    @Nested
    @DisplayName("Bean 创建行为契约")
    class BeanCreation {

        @Test
        @DisplayName("自动配置上下文中创建 JWT、service-token 与 CurrentUserArgumentResolver")
        void autoConfigurationCreatesSecurityBeans() {
            contextRunner.run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context).hasSingleBean(JwtTokenProvider.class);
                assertThat(context).hasSingleBean(ServiceTokenProvider.class);
                assertThat(context).hasSingleBean(CurrentUserArgumentResolver.class);
            });
        }
    }

    @Nested
    @DisplayName("addArgumentResolvers 行为契约")
    class AddArgumentResolvers {

        @Test
        @DisplayName("注册 CurrentUserArgumentResolver 到 resolvers 列表")
        void registersCurrentUserArgumentResolver() {
            contextRunner.run(context -> {
                List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
                context.getBean(SecurityAutoConfiguration.class).addArgumentResolvers(resolvers);
                assertThat(resolvers).hasSize(1);
                assertThat(resolvers.get(0)).isSameAs(context.getBean(CurrentUserArgumentResolver.class));
            });
        }
    }
}
