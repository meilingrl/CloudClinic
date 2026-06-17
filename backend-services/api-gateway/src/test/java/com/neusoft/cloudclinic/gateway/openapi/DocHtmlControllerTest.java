package com.neusoft.cloudclinic.gateway.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.gateway.ApiGatewayApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(classes = ApiGatewayApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class DocHtmlControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("/doc.html 跳转到可访问的 WebFlux 静态 Swagger UI 页面")
    void docHtmlRedirectTargetIsAccessible() {
        webTestClient.get()
                .uri("/doc.html")
                .exchange()
                .expectStatus().isFound()
                .expectHeader().valueEquals(HttpHeaders.LOCATION, "/swagger-ui/doc.html");

        webTestClient.get()
                .uri("/swagger-ui/doc.html")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains("SwaggerUIBundle")
                        .contains("configUrl: \"/v3/api-docs/swagger-config\""));

        webTestClient.get()
                .uri("/webjars/swagger-ui/5.32.2/swagger-ui.css")
                .exchange()
                .expectStatus().isOk();
    }
}
