package com.neusoft.cloudclinic.auth.application;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

class ServiceTokenGuardTest {

    @Test
    void missingOrMalformedHeaderThrowsServiceAuthRequired() {
        ServiceTokenGuard guard = new ServiceTokenGuard(mock(ServiceTokenProvider.class));

        assertServiceAuthRequired(() -> guard.requireScope(null, "auth.account.bind", "trace-1"));
        assertServiceAuthRequired(() -> guard.requireScope(" ", "auth.account.bind", "trace-1"));
        assertServiceAuthRequired(() -> guard.requireScope("Basic token", "auth.account.bind", "trace-1"));
        assertServiceAuthRequired(() -> guard.requireScope("Bearer   ", "auth.account.bind", "trace-1"));
    }

    @Test
    void validBearerTokenIsTrimmedValidatedAndReturned() {
        ServiceTokenProvider provider = mock(ServiceTokenProvider.class);
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);
        Claims claims = Jwts.claims().add("scope", "auth.account.bind").build();
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);

        when(jws.getPayload()).thenReturn(claims);
        when(provider.parseAndValidate("service-token", "auth-service")).thenReturn(jws);

        Claims result = guard.requireScope("Bearer   service-token   ", "auth.account.bind", "trace-1");

        assertThat(result).isSameAs(claims);
        verify(provider).parseAndValidate("service-token", "auth-service");
        verify(provider).validateScope(claims, "auth.account.bind");
        verify(provider).validateTraceId(claims, "trace-1");
    }

    @Test
    void providerAuthErrorsArePropagated() {
        ServiceTokenProvider provider = mock(ServiceTokenProvider.class);
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);

        when(provider.parseAndValidate("expired", "auth-service"))
                .thenThrow(new BusinessException(ErrorCode.SERVICE_TOKEN_EXPIRED));

        assertThatThrownBy(() -> guard.requireScope("Bearer expired", "auth.account.bind", "trace-1"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SERVICE_TOKEN_EXPIRED);
    }

    @Test
    void scopeValidationErrorsArePropagated() {
        ServiceTokenProvider provider = mock(ServiceTokenProvider.class);
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);
        Claims claims = Jwts.claims().add("scope", "auth.account.disable").build();
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);

        when(jws.getPayload()).thenReturn(claims);
        when(provider.parseAndValidate("token", "auth-service")).thenReturn(jws);
        org.mockito.Mockito.doThrow(new BusinessException(ErrorCode.SERVICE_SCOPE_DENIED))
                .when(provider).validateScope(claims, "auth.account.bind");

        assertThatThrownBy(() -> guard.requireScope("Bearer token", "auth.account.bind", "trace-1"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED);
    }

    @Test
    void traceIdValidationErrorsArePropagated() {
        ServiceTokenProvider provider = mock(ServiceTokenProvider.class);
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);
        Claims claims = Jwts.claims().add("scope", "auth.account.bind").build();
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);

        when(jws.getPayload()).thenReturn(claims);
        when(provider.parseAndValidate("token", "auth-service")).thenReturn(jws);
        doThrow(new BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED))
                .when(provider).validateTraceId(claims, "trace-header");

        assertThatThrownBy(() -> guard.requireScope("Bearer token", "auth.account.bind", "trace-header"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    private void assertServiceAuthRequired(ThrowingCall call) {
        assertThatThrownBy(call::invoke)
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @FunctionalInterface
    private interface ThrowingCall {
        void invoke();
    }
}
