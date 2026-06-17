package com.neusoft.cloudclinic.patient.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PatientJwtAuthenticationFilterTest {

    private final JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
    private final PatientJwtAuthenticationFilter filter = new PatientJwtAuthenticationFilter(
            jwtTokenProvider, new ObjectMapper().registerModule(new JavaTimeModule()));

    @AfterEach
    void clearSecurity() {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldNotFilterSkipsRegister() throws Exception {
        assertBypassed("POST", "/api/patient/register");
    }

    @Test
    void shouldNotFilterSkipsLogin() throws Exception {
        assertBypassed("POST", "/api/patient/login");
    }

    @Test
    void shouldNotFilterSkipsInternalPatient() throws Exception {
        assertBypassed("POST", "/api/internal/patient/pre-consultations/bind-registration");
    }

    @Test
    void shouldNotFilterSkipsSwagger() throws Exception {
        assertBypassed("GET", "/swagger-ui.html");
        assertBypassed("GET", "/v3/api-docs/patient-service");
        assertBypassed("GET", "/doc.html");
        assertBypassed("GET", "/webjars/swagger-ui.css");
        assertBypassed("GET", "/knife4j/doc.html");
    }

    @Test
    void shouldNotFilterSkipsHealth() throws Exception {
        assertBypassed("GET", "/actuator/health");
    }

    @Test
    void triageConsultAllowsAnonymousWithoutToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/triage/consult");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isTrue();
        verifyNoInteractions(jwtTokenProvider);
    }

    @Test
    void validJwtWritesCurrentUserHolderAndSecurityContext() throws Exception {
        Claims claims = mock(Claims.class);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/patient/info");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);
        FilterChain chain = (req, res) -> {
            called.set(true);
            assertThat(CurrentUserHolder.get().getAccountId()).isEqualTo(1L);
            assertThat(SecurityContextHolder.getContext().getAuthentication())
                    .isInstanceOf(PatientAuthenticationToken.class);
        };

        when(jwtTokenProvider.parseClaims("valid-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("PATIENT");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("PATIENT"));
        when(jwtTokenProvider.getPatientId(claims)).thenReturn(100L);
        when(jwtTokenProvider.getTenant(claims)).thenReturn("default");
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);

        filter.doFilter(request, response, chain);

        assertThat(called).isTrue();
    }

    @Test
    void invalidTokenReturns401AuthRequired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/patient/info");
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenProvider.parseClaims("invalid")).thenThrow(new JwtException("invalid"));

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    @Test
    void expiredTokenReturnsTokenExpired() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/patient/info");
        request.addHeader("Authorization", "Bearer expired");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenProvider.parseClaims("expired")).thenThrow(new ExpiredJwtException(null, null, "expired"));

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.TOKEN_EXPIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("TOKEN_EXPIRED");
    }

    private void assertBypassed(String method, String path) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).as(path).isTrue();
        verifyNoInteractions(jwtTokenProvider);
    }
}
