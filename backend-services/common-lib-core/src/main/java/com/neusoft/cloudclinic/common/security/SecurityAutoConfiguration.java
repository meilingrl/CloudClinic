package com.neusoft.cloudclinic.common.security;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, ServiceTokenProperties.class})
public class SecurityAutoConfiguration implements WebMvcConfigurer {

    private final ObjectProvider<CurrentUserArgumentResolver> currentUserArgumentResolver;

    public SecurityAutoConfiguration(ObjectProvider<CurrentUserArgumentResolver> currentUserArgumentResolver) {
        this.currentUserArgumentResolver = currentUserArgumentResolver;
    }

    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties jwtProperties) {
        return new JwtTokenProvider(jwtProperties);
    }

    @Bean
    public ServiceTokenProvider serviceTokenProvider(ServiceTokenProperties serviceTokenProperties) {
        return new ServiceTokenProvider(serviceTokenProperties);
    }

    @Bean
    public CurrentUserArgumentResolver currentUserArgumentResolver(JwtTokenProvider jwtTokenProvider) {
        return new CurrentUserArgumentResolver(jwtTokenProvider);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        CurrentUserArgumentResolver resolver = currentUserArgumentResolver.getIfAvailable();
        if (resolver != null) {
            resolvers.add(resolver);
        }
    }
}
