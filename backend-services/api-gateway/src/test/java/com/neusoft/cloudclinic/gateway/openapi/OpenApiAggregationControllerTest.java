package com.neusoft.cloudclinic.gateway.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.sun.net.httpserver.HttpServer;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

class OpenApiAggregationControllerTest {

    private static final List<ServiceExpectation> EXPECTED_SERVICES = List.of(
            new ServiceExpectation("auth", "认证服务", "http://auth-service:8101/v3/api-docs"),
            new ServiceExpectation("catalog", "目录服务", "http://catalog-service:8102/v3/api-docs"),
            new ServiceExpectation("patient", "患者服务", "http://patient-service:8103/v3/api-docs"),
            new ServiceExpectation("registration", "挂号服务", "http://registration-service:8104/v3/api-docs"),
            new ServiceExpectation("outpatient", "门诊服务", "http://outpatient-service:8105/v3/api-docs"),
            new ServiceExpectation("medical-tech", "医技服务", "http://medical-tech-service:8106/v3/api-docs"),
            new ServiceExpectation("treatment", "治疗服务", "http://treatment-service:8107/v3/api-docs"),
            new ServiceExpectation("prescription", "处方服务", "http://prescription-service:8108/v3/api-docs"),
            new ServiceExpectation("billing", "计费服务", "http://billing-service:8109/v3/api-docs"),
            new ServiceExpectation("pharmacy", "药房服务", "http://pharmacy-service:8110/v3/api-docs"),
            new ServiceExpectation("medical-record", "病历服务", "http://medical-record-service:8111/v3/api-docs"),
            new ServiceExpectation("ai", "AI 服务", "http://ai-service:8112/v3/api-docs"),
            new ServiceExpectation("notification", "通知服务", "http://notification-service:8113/v3/api-docs"),
            new ServiceExpectation("ops", "运维服务", "http://ops-service:8114/v3/api-docs"));

    @Test
    @DisplayName("swagger-config 返回全部下游服务分组 url")
    void swaggerConfigReturnsAllConfiguredUrls() {
        OpenApiAggregationController controller = controller(properties(EXPECTED_SERVICES));

        List<Map<String, String>> expectedUrls = EXPECTED_SERVICES.stream()
                .sorted(java.util.Comparator.comparing(ServiceExpectation::name))
                .map(service -> Map.of("name", service.displayName(), "url", "/v3/api-docs/" + service.name()))
                .toList();

        StepVerifier.create(controller.swaggerConfig())
                .assertNext(config -> assertThat(config.get("urls")).isEqualTo(expectedUrls))
                .verifyComplete();
    }

    @Test
    @DisplayName("gatewayApiDocs 返回网关自身 OpenAPI JSON")
    void gatewayApiDocs() {
        OpenApiAggregationController controller = controller(properties(EXPECTED_SERVICES));

        StepVerifier.create(controller.gatewayApiDocs())
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).contains("Gateway");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("未知服务返回 NOT_FOUND 风格响应")
    void unknownServiceReturnsNotFound() {
        OpenApiAggregationController controller = controller(properties(EXPECTED_SERVICES));

        StepVerifier.create(controller.serviceApiDocs("missing"))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).contains("NOT_FOUND");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("已配置服务文档成功透传下游 OpenAPI JSON")
    void configuredServiceApiDocsProxyDownstreamJson() throws Exception {
        String body = "{\"openapi\":\"3.1.0\",\"info\":{\"title\":\"Auth Service\"}}";
        LocalOpenApiServer server = LocalOpenApiServer.start(body);
        try {
            OpenApiAggregationController controller = controller(properties(List.of(
                    new ServiceExpectation("auth", "认证服务", server.url()))));

            StepVerifier.create(controller.serviceApiDocs("auth"))
                    .assertNext(response -> {
                        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(response.getBody()).isEqualTo(body);
                    })
                    .verifyComplete();
        } finally {
            server.close();
        }
    }

    @Test
    @DisplayName("已配置服务下游不可用时返回 DOWNSTREAM_UNAVAILABLE")
    void configuredServiceApiDocsReturnsDownstreamUnavailable() throws Exception {
        LocalOpenApiServer server = LocalOpenApiServer.start("{}");
        String unavailableUrl = server.url();
        server.close();
        OpenApiAggregationController controller = controller(properties(List.of(
                new ServiceExpectation("auth", "认证服务", unavailableUrl))));

        StepVerifier.create(controller.serviceApiDocs("auth"))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(response.getBody()).contains(ErrorCode.DOWNSTREAM_UNAVAILABLE.code());
                })
                .verifyComplete();
    }

    private OpenApiAggregationController controller(OpenApiAggregationProperties properties) {
        return new OpenApiAggregationController(
                properties,
                WebClient.builder(),
                new ObjectMapper().findAndRegisterModules(),
                new OpenAPI().info(new Info().title("Gateway").version("0.0.1")));
    }

    private OpenApiAggregationProperties properties(List<ServiceExpectation> services) {
        OpenApiAggregationProperties properties = new OpenApiAggregationProperties();
        properties.setServices(services.stream().map(service -> {
            OpenApiAggregationProperties.ServiceDoc serviceDoc = new OpenApiAggregationProperties.ServiceDoc();
            serviceDoc.setName(service.name());
            serviceDoc.setDisplayName(service.displayName());
            serviceDoc.setUrl(service.url());
            return serviceDoc;
        }).toList());
        return properties;
    }

    private record ServiceExpectation(String name, String displayName, String url) {
    }

    private static final class LocalOpenApiServer implements AutoCloseable {

        private final HttpServer server;

        private LocalOpenApiServer(HttpServer server) {
            this.server = server;
        }

        static LocalOpenApiServer start(String body) throws IOException {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/v3/api-docs", exchange -> {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream responseBody = exchange.getResponseBody()) {
                    responseBody.write(bytes);
                }
            });
            server.start();
            return new LocalOpenApiServer(server);
        }

        String url() {
            return "http://127.0.0.1:" + server.getAddress().getPort() + "/v3/api-docs";
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }
}
