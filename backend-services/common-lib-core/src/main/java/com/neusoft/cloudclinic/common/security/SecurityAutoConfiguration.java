package com.neusoft.cloudclinic.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, ServiceTokenProperties.class})
public class SecurityAutoConfiguration implements WebMvcConfigurer {

    private final JwtTokenProvider jwtTokenProvider;

    public SecurityAutoConfiguration(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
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
        resolvers.add(currentUserArgumentResolver(jwtTokenProvider));
    }
}
