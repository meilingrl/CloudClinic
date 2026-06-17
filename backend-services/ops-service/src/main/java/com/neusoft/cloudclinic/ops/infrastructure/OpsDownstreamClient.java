package com.neusoft.cloudclinic.ops.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.ops.config.OpsTargetProperties;
import com.neusoft.cloudclinic.ops.dto.OpsCommandRequest;
import com.neusoft.cloudclinic.ops.dto.OpsCommandResponse;
import com.neusoft.cloudclinic.ops.dto.OpsEventStream;
import com.neusoft.cloudclinic.ops.dto.OpsServiceEventResult;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpsDownstreamClient {

    private static final String CALLER_SERVICE = "ops-service";
    private final RestClient.Builder restClientBuilder;
    private final ServiceTokenProvider serviceTokenProvider;

    public OpsDownstreamClient(RestClient.Builder restClientBuilder, ServiceTokenProvider serviceTokenProvider) {
        this.restClientBuilder = restClientBuilder;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public OpsServiceEventResult fetch(OpsTargetProperties.Target target, OpsEventStream stream, String traceId,
            String tenant) {
        if (!target.isEnabled()) {
            return OpsServiceEventResult.disabled(target.getServiceName(), stream);
        }
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, target.getServiceName(), stream.readScope(),
                traceId, tenant);
        try {
            JsonNode response = restClientBuilder.clone().baseUrl(target.getBaseUrl()).build()
                    .get()
                    .uri(target.getOpsBasePath() + "/" + stream.pathSegment())
                    .header(SecurityConstants.AUTHORIZATION_HEADER, SecurityConstants.BEARER_PREFIX + token)
                    .header(SecurityConstants.X_TRACE_ID, traceId == null ? "" : traceId)
                    .retrieve()
                    .body(JsonNode.class);
            return OpsServiceEventResult.ok(target.getServiceName(), stream, unwrapData(response));
        } catch (RestClientException | IllegalArgumentException e) {
            return OpsServiceEventResult.degraded(target.getServiceName(), stream, e.getClass().getSimpleName());
        }
    }

    public OpsCommandResponse command(OpsTargetProperties.Target target, OpsEventStream stream, Long eventId,
            String action, OpsCommandRequest request, String traceId, String idempotencyKey) {
        String scope = switch (action) {
            case "replay" -> "ops.event.replay";
            case "skip" -> "ops.event.skip";
            default -> throw new IllegalArgumentException("Unsupported ops action: " + action);
        };
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, target.getServiceName(), scope, traceId,
                request.tenant());
        try {
            JsonNode response = restClientBuilder.clone().baseUrl(target.getBaseUrl()).build()
                    .post()
                    .uri(target.getOpsBasePath() + "/" + stream.pathSegment() + "/" + eventId + "/" + action)
                    .header(SecurityConstants.AUTHORIZATION_HEADER, SecurityConstants.BEARER_PREFIX + token)
                    .header(SecurityConstants.X_TRACE_ID, traceId == null ? "" : traceId)
                    .header("Idempotency-Key", idempotencyKey == null ? "" : idempotencyKey)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);
            return OpsCommandResponse.ok(target.getServiceName(), stream, eventId, action, unwrapData(response));
        } catch (RestClientException | IllegalArgumentException e) {
            return OpsCommandResponse.degraded(target.getServiceName(), stream, eventId, action,
                    e.getClass().getSimpleName());
        }
    }

    private JsonNode unwrapData(JsonNode response) {
        return Optional.ofNullable(response)
                .map(node -> node.get("data"))
                .orElse(response);
    }

    public boolean commandWouldUseScope(String action, String expectedScope) {
        String scope = switch (action) {
            case "replay" -> "ops.event.replay";
            case "skip" -> "ops.event.skip";
            default -> "";
        };
        return scope.equals(expectedScope);
    }
}
