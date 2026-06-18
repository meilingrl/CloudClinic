package com.neusoft.cloudclinic.billing.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BillingJwtAuthenticationFilterTest {

    private final JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
    private final BillingJwtAuthenticationFilter filter = new BillingJwtAuthenticationFilter(
            jwtTokenProvider, new ObjectMapper().registerModule(new JavaTimeModule()));

    @AfterEach
    void clearSecurityContext() {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void internalDocumentationAndHealthPathsBypassUserJwtParsing() throws Exception {
        String[] bypassedPaths = {
                "/api/internal/billing/charge-bills",
                "/swagger-ui.html",
                "/swagger-ui/index.html",
                "/v3/api-docs/billing-service",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html",
                "/actuator/health"
        };

        for (String path : bypassedPaths) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
            request.addHeader("Authorization", "Bearer service-token");
            MockHttpServletResponse response = new MockHttpServletResponse();
            AtomicBoolean called = new AtomicBoolean(false);

            filter.doFilter(request, response, (req, res) -> called.set(true));

            assertThat(called).as(path).isTrue();
            assertThat(response.getStatus()).as(path).isEqualTo(200);
        }
        verify(jwtTokenProvider, never()).parseClaims("service-token");
    }

    @Test
    void missingAuthorizationContinuesToSpringSecurityEntryPoint() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isTrue();
        assertThat(response.getContentAsString()).isBlank();
        verify(jwtTokenProvider, never()).parseClaims(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void blankBearerReturnsAuthRequired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
        verify(jwtTokenProvider, never()).parseClaims(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void bearerPrefixWithoutTokenReturnsAuthRequired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
        verify(jwtTokenProvider, never()).parseClaims(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void whitespaceOnlyBearerTokenReturnsAuthRequired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer    ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
        verify(jwtTokenProvider, never()).parseClaims(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void nonBearerAuthorizationContinuesToSpringSecurityEntryPoint() throws Exception {
        String[] authorizations = {
                "Basic token",
                "BearerToken token",
                "bearer token"
        };

        for (String authorization : authorizations) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
            request.addHeader("Authorization", authorization);
            MockHttpServletResponse response = new MockHttpServletResponse();
            AtomicBoolean called = new AtomicBoolean(false);

            filter.doFilter(request, response, (req, res) -> called.set(true));

            assertThat(called).as(authorization).isTrue();
            assertThat(response.getContentAsString()).as(authorization).isBlank();
        }
        verify(jwtTokenProvider, never()).parseClaims(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void bearerTokenWithExtraWhitespaceParsesTrimmedToken() throws Exception {
        Claims claims = Jwts.claims().build();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer    access-token   ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
        verify(jwtTokenProvider).parseClaims("access-token");
    }

    @Test
    void invalidUserJwtReturnsAuthRequired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer broken");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        when(jwtTokenProvider.parseClaims("broken")).thenThrow(new JwtException("invalid"));

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    @Test
    void expiredUserJwtReturnsTokenExpired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer expired");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        when(jwtTokenProvider.parseClaims("expired")).thenThrow(new ExpiredJwtException(null, null, "expired"));

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.TOKEN_EXPIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("TOKEN_EXPIRED");
    }

    @Test
    void validUserJwtWritesCurrentUserAndSecurityContext() throws Exception {
        Claims claims = Jwts.claims().build();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/billing/charge-bills");
        request.addHeader("Authorization", "Bearer access-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);
        FilterChain chain = (req, res) -> {
            called.set(true);
            assertThat(CurrentUserHolder.get().getAccountId()).isEqualTo(1L);
            assertThat(CurrentUserHolder.get().getActiveRole()).isEqualTo("PATIENT");
            assertThat(CurrentUserHolder.get().getRoles()).containsExactly("PATIENT");
            assertThat(CurrentUserHolder.get().getPatientId()).isEqualTo(7L);
            assertThat(CurrentUserHolder.get().getStaffId()).isEqualTo(8L);
            assertThat(CurrentUserHolder.get().getDepartmentId()).isEqualTo(9L);
            assertThat(CurrentUserHolder.get().getProfileId()).isEqualTo(10L);
            assertThat(CurrentUserHolder.get().getTenant()).isEqualTo("default");
            assertThat(CurrentUserHolder.get().getPermissionsVersion()).isEqualTo(11L);
            assertThat(CurrentUserHolder.get().getTokenVersion()).isEqualTo(12L);
            assertThat(SecurityContextHolder.getContext().getAuthentication())
                    .isInstanceOf(BillingAuthenticationToken.class)
                    .extracting(authentication -> authentication.getAuthorities().iterator().next().getAuthority())
                    .isEqualTo("ROLE_PATIENT");
        };

        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("PATIENT");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("PATIENT"));
        when(jwtTokenProvider.getPatientId(claims)).thenReturn(7L);
        when(jwtTokenProvider.getStaffId(claims)).thenReturn(8L);
        when(jwtTokenProvider.getDepartmentId(claims)).thenReturn(9L);
        when(jwtTokenProvider.getProfileId(claims)).thenReturn(10L);
        when(jwtTokenProvider.getTenant(claims)).thenReturn("default");
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(11L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(12L);

        filter.doFilter(request, response, chain);

        assertThat(called).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }
}
