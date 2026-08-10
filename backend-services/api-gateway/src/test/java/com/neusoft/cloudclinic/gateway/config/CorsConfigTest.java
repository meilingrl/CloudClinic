package com.neusoft.cloudclinic.gateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;

class CorsConfigTest {

    @Test
    void usesOnlyConfiguredOriginsAndTrimsWhitespace() {
        CorsConfig config = new CorsConfig("http://localhost:5173, https://clinic.example.com ,");

        CorsConfiguration cors = config.browserCorsConfiguration();

        assertThat(cors.getAllowedOrigins())
                .containsExactly("http://localhost:5173", "https://clinic.example.com");
        assertThat(cors.getAllowedOrigins()).doesNotContain("*");
        assertThat(cors.getAllowCredentials()).isTrue();
    }
}
