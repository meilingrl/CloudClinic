package com.neusoft.cloudclinic.ops.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI opsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CloudClinic Ops Service")
                .description("Internal aggregation APIs for outbox, inbox, dead-letter replay and skip operations")
                .version("0.0.1"));
    }
}
