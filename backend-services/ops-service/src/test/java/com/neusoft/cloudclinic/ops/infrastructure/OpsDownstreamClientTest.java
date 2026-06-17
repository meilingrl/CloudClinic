package com.neusoft.cloudclinic.ops.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsDownstreamStatus;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpsDownstreamClientTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());

    @Test
    void fetchUsesServiceTokenForOutboxEndpoint() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OpsDownstreamClient client = new OpsDownstreamClient(builder, provider);
        server.expect(once(), requestTo("http://billing-service:8109/api/internal/billing/ops/outbox"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-1"))
                .andExpect(request -> assertServiceToken(request.getHeaders(), "billing-service", "ops.outbox.read"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\",\"data\":[{\"id\":1}]}", MediaType.APPLICATION_JSON));

        var result = client.fetch(target("billing-service", "http://billing-service:8109"), OpsEventStream.OUTBOX,
                "trace-1", "tenant-a");

        assertThat(result.status()).isEqualTo(OpsDownstreamStatus.OK);
        assertThat(result.data().get(0).get("id").asLong()).isEqualTo(1L);
        server.verify();
    }

    @Test
    void fetchReturnsDegradedWhenDownstreamUnavailable() {
        OpsDownstreamClient client = new OpsDownstreamClient(RestClient.builder(), provider);

        var result = client.fetch(target("billing-service", "http://127.0.0.1:9"), OpsEventStream.INBOX,
                "trace-2", null);

        assertThat(result.status()).isEqualTo(OpsDownstreamStatus.DEGRADED);
        assertThat(result.data()).isNull();
    }

    @Test
    void commandForwardsReplayTraceAndIdempotencyKey() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OpsDownstreamClient client = new OpsDownstreamClient(builder, provider);
        server.expect(once(), requestTo("http://billing-service:8109/api/internal/billing/ops/outbox/99/replay"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-3"))
                .andExpect(header("Idempotency-Key", "idem-3"))
                .andExpect(request -> assertServiceToken(request.getHeaders(), "billing-service", "ops.event.replay"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\",\"data\":{\"accepted\":true}}",
                        MediaType.APPLICATION_JSON));

        var result = client.command(target("billing-service", "http://billing-service:8109"), OpsEventStream.OUTBOX,
                99L, "replay", new OpsCommandRequest("billing-service", "retry", "ops", "tenant-a"),
                "trace-3", "idem-3");

        assertThat(result.status()).isEqualTo(OpsDownstreamStatus.OK);
        assertThat(result.data().get("accepted").asBoolean()).isTrue();
        server.verify();
    }

    @Test
    void commandForwardsSkipScope() {
        assertThat(new OpsDownstreamClient(RestClient.builder(), provider)
                .commandWouldUseScope("skip", "ops.event.skip")).isTrue();
    }

    private OpsTargetProperties.Target target(String serviceName, String baseUrl) {
        OpsTargetProperties.Target target = new OpsTargetProperties.Target();
        target.setServiceName(serviceName);
        target.setBaseUrl(baseUrl);
        return target;
    }

    private void assertServiceToken(HttpHeaders headers, String audience, String scope) throws IOException {
        String auth = headers.getFirst(SecurityConstants.AUTHORIZATION_HEADER);
        assertThat(auth).startsWith(SecurityConstants.BEARER_PREFIX);
        Claims claims = provider.parseAndValidate(auth.substring(SecurityConstants.BEARER_PREFIX.length()), audience)
                .getPayload();
        assertThat(claims.getSubject()).isEqualTo("ops-service");
        assertThat(claims.get("scope", String.class)).isEqualTo(scope);
        assertThat(claims.get("traceId", String.class)).isNotBlank();
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setIssuer("cloudclinic-service");
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        properties.setTtlSeconds(300L);
        return properties;
    }
}
