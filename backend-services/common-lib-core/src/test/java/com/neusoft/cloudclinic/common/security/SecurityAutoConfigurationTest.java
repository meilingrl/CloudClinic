package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class SecurityAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SecurityAutoConfiguration.class, SecurityMvcSupportAutoConfiguration.class))
            .withPropertyValues(
                    "cloudclinic.jwt.signing-secret=default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256",
                    "cloudclinic.service-token.secret=default-dev-service-token-secret-key-at-least-256-bits-long");

    @Nested
    @DisplayName("Bean 创建行为契约")
    class BeanCreation {

        @Test
        @DisplayName("自动配置上下文中创建 JWT 与 service-token")
        void autoConfigurationCreatesSecurityBeans() {
            contextRunner.run(context -> {
                assertThat(context).hasNotFailed();
                assertThat(context).hasSingleBean(JwtTokenProvider.class);
                assertThat(context).hasSingleBean(ServiceTokenProvider.class);
            });
        }

        @Test
        @DisplayName("无 MVC classpath 与 Servlet WebApplicationType 时不创建 MVC resolver/configurer")
        void doesNotCreateMvcSupportInNonServletContext() {
            contextRunner.run(context -> {
                assertThat(context).doesNotHaveBean(CurrentUserArgumentResolver.class);
                assertThat(context).doesNotHaveBean(CurrentUserWebMvcConfigurerFactoryBean.class);
            });
        }
    }
}
