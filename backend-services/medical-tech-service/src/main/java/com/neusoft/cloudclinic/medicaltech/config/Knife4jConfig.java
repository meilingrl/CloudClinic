package com.neusoft.cloudclinic.medicaltech.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI medicaltechOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CloudClinic Medical Tech Service")
                .description("Examination, lab test, AI preliminary report review and final result APIs")
                .version("0.0.1"));
    }
}
