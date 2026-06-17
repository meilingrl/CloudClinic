package com.neusoft.cloudclinic.catalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI catalogOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CloudClinic Catalog Service")
                .description("基础资料、医生档案和正式排班接口")
                .version("v1"));
    }

    @Bean
    public GroupedOpenApi catalogApiGroup() {
        return GroupedOpenApi.builder()
                .group("catalog")
                .pathsToMatch("/api/catalog/**", "/api/doctor/**", "/api/internal/catalog/**")
                .build();
    }
}
