package com.neusoft.cloudclinic.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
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
                        .description("智慧云脑诊疗平台 API 文档"));
    }
}
