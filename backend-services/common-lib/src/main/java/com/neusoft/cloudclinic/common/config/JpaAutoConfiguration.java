package com.neusoft.cloudclinic.common.config;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAutoConfiguration {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            CurrentUserInfo user = CurrentUserHolder.get();
            if (user != null && user.getAccountId() != null) {
                return Optional.of(String.valueOf(user.getAccountId()));
            }
            return Optional.of("system");
        };
    }
}
