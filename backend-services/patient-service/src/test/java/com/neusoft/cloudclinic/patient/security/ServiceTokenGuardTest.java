package com.neusoft.cloudclinic.patient.security;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServiceTokenGuardTest {

    private final ServiceTokenProvider serviceTokenProvider = mock(ServiceTokenProvider.class);
    private final ServiceTokenGuard guard = new ServiceTokenGuard(serviceTokenProvider);

    @Test
    void missingAuthorizationThrowsServiceAuthRequired() {
        assertBusinessError(() -> guard.requireScope(null, "patient.preconsultation.bind", "trace-1"), ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @Test
    void blankAuthorizationThrowsServiceAuthRequired() {
        assertBusinessError(() -> guard.requireScope("  ", "patient.preconsultation.bind", "trace-1"), ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @Test
    void nonBearerAuthorizationThrowsServiceAuthRequired() {
        assertBusinessError(() -> guard.requireScope("Basic abc", "patient.preconsultation.bind", "trace-1"), ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @Test
    void blankTokenThrowsServiceAuthRequired() {
        assertBusinessError(() -> guard.requireScope("Bearer  ", "patient.preconsultation.bind", "trace-1"), ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @Test
    void validTokenWithCorrectScopeReturnsClaims() {
        Claims claims = Jwts.claims().add("scope", "patient.preconsultation.bind").build();
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);
        when(serviceTokenProvider.parseAndValidate("token", "patient-service")).thenReturn(jws);

        Claims result = guard.requireScope("Bearer token", "patient.preconsultation.bind", "trace-1");

        assertThat(result).isSameAs(claims);
        verify(serviceTokenProvider).validateScope(claims, "patient.preconsultation.bind");
    }

    @Test
    void invalidTokenThrowsServiceAuthRequired() {
        when(serviceTokenProvider.parseAndValidate("bad", "patient-service"))
                .thenThrow(new BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED));

        assertBusinessError(() -> guard.requireScope("Bearer bad", "patient.preconsultation.bind", "trace-1"),
                ErrorCode.SERVICE_AUTH_REQUIRED);
    }

    @Test
    void scopeMismatchThrowsServiceScopeDenied() {
        Claims claims = Jwts.claims().add("scope", "patient.summary.read").build();
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        when(jws.getPayload()).thenReturn(claims);
        when(serviceTokenProvider.parseAndValidate("token", "patient-service")).thenReturn(jws);
        doThrow(new BusinessException(ErrorCode.SERVICE_SCOPE_DENIED))
                .when(serviceTokenProvider).validateScope(claims, "patient.preconsultation.bind");

        assertBusinessError(() -> guard.requireScope("Bearer token", "patient.preconsultation.bind", "trace-1"),
                ErrorCode.SERVICE_SCOPE_DENIED);
    }

    private void assertBusinessError(ThrowingCall call, ErrorCode errorCode) {
        assertThatThrownBy(call::invoke)
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(errorCode);
    }

    @FunctionalInterface
    private interface ThrowingCall {
        void invoke();
    }
}
