package com.neusoft.cloudclinic.outpatient.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI outpatientOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CloudClinic Outpatient Service")
                .description("Visit case, consultation, diagnosis and outpatient order APIs")
                .version("0.0.1"));
    }
}
