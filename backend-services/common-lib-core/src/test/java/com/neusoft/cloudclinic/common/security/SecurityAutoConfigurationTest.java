package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

class SecurityAutoConfigurationTest {

    private SecurityAutoConfiguration configuration;
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        JwtProperties jwtProps = new JwtProperties();
        jwtProps.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        jwtProps.setIssuer("cloudclinic");
        jwtTokenProvider = new JwtTokenProvider(jwtProps);
        configuration = new SecurityAutoConfiguration(jwtTokenProvider);
    }

    @Nested
    @DisplayName("Bean 创建行为契约")
    class BeanCreation {

        @Test
        @DisplayName("jwtTokenProvider 方法返回非空实例")
        void jwtTokenProviderBean() {
            JwtProperties props = new JwtProperties();
            props.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            assertThat(configuration.jwtTokenProvider(props)).isNotNull();
        }

        @Test
        @DisplayName("serviceTokenProvider 方法返回非空实例")
        void serviceTokenProviderBean() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            props.setSecret("default-dev-service-token-secret-key-at-least-256-bits-long");
            assertThat(configuration.serviceTokenProvider(props)).isNotNull();
        }

        @Test
        @DisplayName("currentUserArgumentResolver 方法返回非空实例")
        void currentUserArgumentResolverBean() {
            assertThat(configuration.currentUserArgumentResolver(jwtTokenProvider)).isNotNull();
        }
    }

    @Nested
    @DisplayName("addArgumentResolvers 行为契约")
    class AddArgumentResolvers {

        @Test
        @DisplayName("注册 CurrentUserArgumentResolver 到 resolvers 列表")
        void registersCurrentUserArgumentResolver() {
            List<HandlerMethodArgumentResolver> resolvers = new ArrayList<>();
            configuration.addArgumentResolvers(resolvers);
            assertThat(resolvers).hasSize(1);
            assertThat(resolvers.get(0)).isInstanceOf(CurrentUserArgumentResolver.class);
        }
    }
}
