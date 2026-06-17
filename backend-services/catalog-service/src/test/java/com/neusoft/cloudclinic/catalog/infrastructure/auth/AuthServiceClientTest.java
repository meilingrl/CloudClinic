package com.neusoft.cloudclinic.catalog.infrastructure.auth;

import com.neusoft.cloudclinic.catalog.infrastructure.auth.dto.BindAccountRolesCommand;
import com.neusoft.cloudclinic.catalog.infrastructure.auth.dto.DisableAccountCommand;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withTooManyRequests;

class AuthServiceClientTest {

    private final ServiceTokenProvider serviceTokenProvider = mock(ServiceTokenProvider.class);
    private MockRestServiceServer server;
    private AuthServiceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://auth-service:8101");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new AuthServiceClient(builder.build(), serviceTokenProvider);
    }

    @Test
    void bindAccountRolesSendsServiceTokenHeadersAndBody() {
        BindAccountRolesCommand command = new BindAccountRolesCommand(
                Set.of("DOCTOR"), "DOCTOR", 20L, 10L, 30L, "default");
        when(serviceTokenProvider.generateToken("catalog-service", "auth-service",
                "auth.account.bind", "trace-1", "default")).thenReturn("token-1");

        server.expect(once(), requestTo("http://auth-service:8101/api/internal/auth/accounts/9001/roles"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header(SecurityConstants.AUTHORIZATION_HEADER, "Bearer token-1"))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-1"))
                .andExpect(header(SecurityConstants.X_CALLER_SERVICE, "catalog-service"))
                .andExpect(header(SecurityConstants.X_SERVICE_SCOPE, "auth.account.bind"))
                .andExpect(jsonPath("$.roles[0]").value("DOCTOR"))
                .andExpect(jsonPath("$.defaultRole").value("DOCTOR"))
                .andExpect(jsonPath("$.staffId").value(20))
                .andExpect(jsonPath("$.departmentId").value(10))
                .andExpect(jsonPath("$.profileId").value(30))
                .andExpect(jsonPath("$.tenant").value("default"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\"}", MediaType.APPLICATION_JSON));

        client.bindAccountRoles(9001L, command, "trace-1");

        server.verify();
    }

    @Test
    void disableAccountSendsDisableScopeAndBody() {
        DisableAccountCommand command = new DisableAccountCommand("离职", "default");
        when(serviceTokenProvider.generateToken("catalog-service", "auth-service",
                "auth.account.disable", "trace-2", "default")).thenReturn("token-2");

        server.expect(once(), requestTo("http://auth-service:8101/api/internal/auth/accounts/9002/disable"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.AUTHORIZATION_HEADER, "Bearer token-2"))
                .andExpect(header(SecurityConstants.X_SERVICE_SCOPE, "auth.account.disable"))
                .andExpect(jsonPath("$.reason").value("离职"))
                .andExpect(jsonPath("$.tenant").value("default"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\"}", MediaType.APPLICATION_JSON));

        client.disableAccount(9002L, command, "trace-2");

        server.verify();
    }

    @Test
    void fourHundredResponsesMapToStateConflict() {
        BindAccountRolesCommand command = new BindAccountRolesCommand(
                Set.of("DOCTOR"), "DOCTOR", 20L, 10L, 30L, "default");
        when(serviceTokenProvider.generateToken("catalog-service", "auth-service",
                "auth.account.bind", "trace-3", "default")).thenReturn("token-3");
        server.expect(once(), requestTo("http://auth-service:8101/api/internal/auth/accounts/9003/roles"))
                .andRespond(withTooManyRequests());

        assertThatThrownBy(() -> client.bindAccountRoles(9003L, command, "trace-3"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.STATE_CONFLICT);
    }

    @Test
    void fiveHundredResponsesMapToDownstreamUnavailable() {
        BindAccountRolesCommand command = new BindAccountRolesCommand(
                Set.of("DOCTOR"), "DOCTOR", 20L, 10L, 30L, "default");
        when(serviceTokenProvider.generateToken("catalog-service", "auth-service",
                "auth.account.bind", "trace-4", "default")).thenReturn("token-4");
        server.expect(once(), requestTo("http://auth-service:8101/api/internal/auth/accounts/9004/roles"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.bindAccountRoles(9004L, command, "trace-4"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DOWNSTREAM_UNAVAILABLE);
    }

    @Test
    void timeoutOrConnectionExceptionsMapToDownstreamUnavailable() {
        RestClient failingRestClient = mock(RestClient.class);
        when(failingRestClient.method(HttpMethod.PUT)).thenThrow(new RestClientException("timeout"));
        AuthServiceClient failingClient = new AuthServiceClient(failingRestClient, serviceTokenProvider);
        BindAccountRolesCommand command = new BindAccountRolesCommand(
                Set.of("DOCTOR"), "DOCTOR", 20L, 10L, 30L, "default");
        when(serviceTokenProvider.generateToken("catalog-service", "auth-service",
                "auth.account.bind", "trace-5", "default")).thenReturn("token-5");

        assertThatThrownBy(() -> failingClient.bindAccountRoles(9005L, command, "trace-5"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DOWNSTREAM_UNAVAILABLE);
    }
}
