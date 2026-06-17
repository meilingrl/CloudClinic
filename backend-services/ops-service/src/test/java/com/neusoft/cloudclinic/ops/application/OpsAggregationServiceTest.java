package com.neusoft.cloudclinic.ops.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsDownstreamStatus;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.infrastructure.OpsDownstreamClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class OpsAggregationServiceTest {

    @Test
    void aggregateMarksResponseDegradedWhenAnyTargetFails() {
        OpsTargetProperties properties = new OpsTargetProperties();
        properties.setTargets(List.of(target("billing-service", "http://127.0.0.1:9")));
        OpsAggregationService service = new OpsAggregationService(properties,
                new OpsDownstreamClient(RestClient.builder(), new ServiceTokenProvider(tokenProperties())));

        var response = service.aggregate(OpsEventStream.DEAD_LETTER, "trace", null);

        assertThat(response.degraded()).isTrue();
        assertThat(response.services()).hasSize(1);
        assertThat(response.services().get(0).status()).isEqualTo(OpsDownstreamStatus.DEGRADED);
    }

    private OpsTargetProperties.Target target(String serviceName, String baseUrl) {
        OpsTargetProperties.Target target = new OpsTargetProperties.Target();
        target.setServiceName(serviceName);
        target.setBaseUrl(baseUrl);
        return target;
    }

    private ServiceTokenProperties tokenProperties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        return properties;
    }
}
