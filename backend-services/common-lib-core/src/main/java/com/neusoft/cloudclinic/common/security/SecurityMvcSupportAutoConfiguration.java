package com.neusoft.cloudclinic.common.security;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = SecurityAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = {
        "org.springframework.web.servlet.config.annotation.WebMvcConfigurer",
        "jakarta.servlet.http.HttpServletRequest"
})
public class SecurityMvcSupportAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CurrentUserArgumentResolver currentUserArgumentResolver(JwtTokenProvider jwtTokenProvider) {
        return new CurrentUserArgumentResolver(jwtTokenProvider);
    }

    @Bean
    @ConditionalOnMissingBean(name = "currentUserWebMvcConfigurer")
    public CurrentUserWebMvcConfigurerFactoryBean currentUserWebMvcConfigurer(
            ObjectProvider<CurrentUserArgumentResolver> resolverProvider) {
        return new CurrentUserWebMvcConfigurerFactoryBean(resolverProvider, "org.springframework.web.servlet.config.annotation.WebMvcConfigurer");
    }
}
