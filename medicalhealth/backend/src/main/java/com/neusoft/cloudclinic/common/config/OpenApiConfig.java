package com.neusoft.cloudclinic.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cloudClinicOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智慧云脑诊疗平台 API")
                        .version("0.0.1")
                        .description("基础工程骨架 API 文档"));
    }

    @Bean
    public GroupedOpenApi commonApi() {
        return GroupedOpenApi.builder()
                .group("common")
                .pathsToMatch("/api/common/**", "/api/health", "/api/info")
                .build();
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("auth")
                .pathsToMatch("/api/auth/**", "/api/patient/**")
                .build();
    }

    @Bean
    public GroupedOpenApi businessApi() {
        return GroupedOpenApi.builder()
                .group("business")
                .pathsToMatch("/api/**")
                .pathsToExclude("/api/common/**", "/api/health", "/api/info", "/api/auth/**", "/api/patient/**")
                .build();
    }
}
