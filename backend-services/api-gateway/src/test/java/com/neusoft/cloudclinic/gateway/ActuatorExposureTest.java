package com.neusoft.cloudclinic.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(classes = ApiGatewayApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ActuatorExposureTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("/actuator/health 运行时可访问")
    void healthEndpointIsAccessible() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/actuator/gateway/routes",
            "/actuator/gateway/globalfilters",
            "/actuator/env",
            "/actuator/metrics"
    })
    @DisplayName("gateway 与非 health actuator endpoint 不对外暴露")
    void nonHealthActuatorEndpointsAreNotExposed(String uri) {
        webTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isNotFound();
    }
}
