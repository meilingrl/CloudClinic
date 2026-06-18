package com.neusoft.cloudclinic.ops.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.neusoft.cloudclinic.common.application.IdempotencyService;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsActorContext;
import com.neusoft.cloudclinic.ops.dto.OpsDownstreamStatus;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.infrastructure.OpsDownstreamClient;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class OpsAggregationServiceTest {

    @Test
    void aggregateMarksResponseDegradedWhenAnyTargetFails() {
        OpsTargetProperties properties = new OpsTargetProperties();
        properties.setTargets(List.of(target("billing-service", "http://127.0.0.1:9")));
        OpsAuditService auditService = mock(OpsAuditService.class);
        IdempotencyService idempotencyService = mock(IdempotencyService.class);
        stubIdempotency(idempotencyService);
        OpsAggregationService service = new OpsAggregationService(properties,
                new OpsDownstreamClient(RestClient.builder(), new ServiceTokenProvider(tokenProperties())),
                auditService, idempotencyService);

        OpsActorContext actor = new OpsActorContext("ACCOUNT", "7", "ADMIN", "tenant-a");
        var response = service.aggregate(OpsEventStream.DEAD_LETTER, "trace", actor);

        assertThat(response.degraded()).isTrue();
        assertThat(response.services()).hasSize(1);
        assertThat(response.services().get(0).status()).isEqualTo(OpsDownstreamStatus.DEGRADED);
        verify(auditService).recordAggregate(OpsEventStream.DEAD_LETTER, "trace", actor, response);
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

    @SuppressWarnings("unchecked")
    private void stubIdempotency(IdempotencyService idempotencyService) {
        when(idempotencyService.execute(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocation -> ((Supplier<Object>) invocation.getArgument(5)).get());
    }
}
