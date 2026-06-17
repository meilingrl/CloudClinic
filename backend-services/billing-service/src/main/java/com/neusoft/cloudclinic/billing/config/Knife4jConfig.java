package com.neusoft.cloudclinic.billing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI billingOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("billing-service API")
                .version("v1")
                .description("收费支付服务接口"));
    }
}
