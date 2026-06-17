package com.neusoft.cloudclinic.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OpenApiConfigTest {

    @Test
    @DisplayName("cloudClinicOpenAPI 返回正确 title")
    void title() {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI openAPI = config.cloudClinicOpenAPI();
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("智慧云脑诊疗平台 API");
    }

    @Test
    @DisplayName("cloudClinicOpenAPI 返回正确 version")
    void version() {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI openAPI = config.cloudClinicOpenAPI();
        assertThat(openAPI.getInfo().getVersion()).isEqualTo("0.0.1");
    }

    @Test
    @DisplayName("cloudClinicOpenAPI 返回正确 description")
    void description() {
        OpenApiConfig config = new OpenApiConfig();
        OpenAPI openAPI = config.cloudClinicOpenAPI();
        assertThat(openAPI.getInfo().getDescription()).isEqualTo("智慧云脑诊疗平台 API 文档");
    }

    @Test
    @DisplayName("cloudClinicOpenAPI 仅返回 OpenAPI model 类型")
    void returnsOpenApiModel() {
        assertThat(new OpenApiConfig().cloudClinicOpenAPI()).isInstanceOf(OpenAPI.class);
    }
}
