package com.neusoft.cloudclinic.patient.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public GroupedOpenApi patientCompatApi() {
        return GroupedOpenApi.builder()
                .group("患者入口兼容接口")
                .pathsToMatch("/api/patient/register", "/api/patient/login", "/api/patient/info")
                .build();
    }

    @Bean
    public GroupedOpenApi triageCompatApi() {
        return GroupedOpenApi.builder().group("智能分诊兼容接口").pathsToMatch("/api/triage/**").build();
    }

    @Bean
    public GroupedOpenApi patientProfileApi() {
        return GroupedOpenApi.builder()
                .group("患者档案与预问诊接口")
                .pathsToMatch("/api/patient/profile", "/api/patient/pre-consultations/**")
                .build();
    }

    @Bean
    public GroupedOpenApi patientInternalApi() {
        return GroupedOpenApi.builder().group("患者内部接口").pathsToMatch("/api/internal/patient/**").build();
    }
}
