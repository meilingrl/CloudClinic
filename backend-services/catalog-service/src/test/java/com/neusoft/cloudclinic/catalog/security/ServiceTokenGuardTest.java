package com.neusoft.cloudclinic.catalog.security;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServiceTokenGuardTest {

    @Test
    void missingOrMalformedAuthorizationReturnsServiceAuthRequired() {
        ServiceTokenGuard guard = new ServiceTokenGuard(mock(ServiceTokenProvider.class));

        for (String authorization : List.of("", "Basic abc", "Bearer ")) {
            assertThatThrownBy(() -> guard.requireScope(authorization, "catalog.schedule.reserve-preview", "trace-1"))
                    .isInstanceOfSatisfying(BusinessException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }
        assertThatThrownBy(() -> guard.requireScope(null, "catalog.schedule.reserve-preview", "trace-1"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
    }

    @Test
    void validatesCatalogAudienceAndRequiredScope() {
        ServiceTokenProvider provider = mock(ServiceTokenProvider.class);
        ServiceTokenGuard guard = new ServiceTokenGuard(provider);
        @SuppressWarnings("unchecked")
        Jws<Claims> jws = mock(Jws.class);
        Claims claims = mock(Claims.class);

        when(provider.parseAndValidate("token", "catalog-service")).thenReturn(jws);
        when(jws.getPayload()).thenReturn(claims);

        assertThat(guard.requireScope("Bearer token", "catalog.schedule.reserve-preview", "trace-1")).isSameAs(claims);
        verify(provider).validateScope(claims, "catalog.schedule.reserve-preview");
        verify(provider).validateTraceId(claims, "trace-1");
    }
}
