package com.neusoft.cloudclinic.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI notificationOpenApi() {
        return new OpenAPI().info(new Info()
                .title("notification-service API")
                .version("v1")
                .description("通知落表、已读、游标补拉、NotificationRequestedEvent 接收和 WebSocket 推送"));
    }
}
