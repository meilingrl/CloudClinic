package com.neusoft.cloudclinic.catalog.infrastructure.auth;

import com.neusoft.cloudclinic.catalog.infrastructure.auth.dto.BindAccountRolesCommand;
import com.neusoft.cloudclinic.catalog.infrastructure.auth.dto.DisableAccountCommand;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthServiceClient {

    private static final String CALLER_SERVICE = "catalog-service";
    private static final String TARGET_SERVICE = "auth-service";

    private final RestClient restClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public AuthServiceClient(RestClient restClient, ServiceTokenProvider serviceTokenProvider) {
        this.restClient = restClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void bindAccountRoles(Long accountId, BindAccountRolesCommand command, String traceId) {
        exchange("PUT", "/api/internal/auth/accounts/" + accountId + "/roles",
                "auth.account.bind", command, traceId, command.tenant());
    }

    public void disableAccount(Long accountId, DisableAccountCommand command, String traceId) {
        exchange("POST", "/api/internal/auth/accounts/" + accountId + "/disable",
                "auth.account.disable", command, traceId, command.tenant());
    }

    private void exchange(String method, String path, String scope, Object body, String traceId, String tenant) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE, scope, traceId, tenant);
        try {
            Result<?> result = restClient.method(org.springframework.http.HttpMethod.valueOf(method))
                    .uri(path)
                    .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                    .header(SecurityConstants.X_TRACE_ID, nullToBlank(traceId))
                    .header(SecurityConstants.X_CALLER_SERVICE, CALLER_SERVICE)
                    .header(SecurityConstants.X_SERVICE_SCOPE, scope)
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new BusinessException(ErrorCode.STATE_CONFLICT);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        throw new BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE);
                    })
                    .body(Result.class);
            if (result == null || !"SUCCESS".equals(result.getCode())) {
                throw new BusinessException(ErrorCode.STATE_CONFLICT);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (RestClientException e) {
            throw new BusinessException(ErrorCode.DOWNSTREAM_UNAVAILABLE);
        }
    }

    private String nullToBlank(String value) {
        return value == null ? "" : value;
    }
}
