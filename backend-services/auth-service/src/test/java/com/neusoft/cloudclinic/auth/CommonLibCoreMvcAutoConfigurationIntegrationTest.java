package com.neusoft.cloudclinic.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.exception.CommonMvcExceptionAutoConfiguration;
import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import com.neusoft.cloudclinic.common.security.CurrentUserArgumentResolver;
import com.neusoft.cloudclinic.common.security.SecurityAutoConfiguration;
import com.neusoft.cloudclinic.common.security.SecurityMvcSupportAutoConfiguration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class CommonLibCoreMvcAutoConfigurationIntegrationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    SecurityMvcSupportAutoConfiguration.class,
                    CommonMvcExceptionAutoConfiguration.class))
            .withPropertyValues(
                    "cloudclinic.jwt.signing-secret=default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256",
                    "cloudclinic.service-token.secret=default-dev-service-token-secret-key-at-least-256-bits-long");

    @Test
    @DisplayName("MVC classpath 下注册 CurrentUserArgumentResolver 与可按 WebMvcConfigurer 类型发现的代理")
    void mvcSupportIsDiscoverableByWebMvcConfigurerType() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CurrentUserArgumentResolver.class);
            assertThat(context.getBeansOfType(WebMvcConfigurer.class)).hasSize(1);

            WebMvcConfigurer configurer = context.getBean(WebMvcConfigurer.class);
            List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
            configurer.addArgumentResolvers(resolvers);

            assertThat(resolvers).containsExactly(context.getBean(CurrentUserArgumentResolver.class));
        });
    }

    @Test
    @DisplayName("MVC classpath 下注册 GlobalExceptionHandler")
    void mvcExceptionHandlerIsCreated() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(GlobalExceptionHandler.class));
    }
}
