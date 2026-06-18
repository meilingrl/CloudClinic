package com.neusoft.cloudclinic.catalog.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CatalogJwtAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void internalDocumentationAndHealthPathsBypassUserJwtParsing() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        CatalogJwtAuthenticationFilter filter = new CatalogJwtAuthenticationFilter(jwtTokenProvider, objectMapper());
        String[] bypassedPaths = {
                "/api/internal/catalog/schedules/1/reserve-preview",
                "/api/internal/catalog/schedules/1/reserve",
                "/swagger-ui.html",
                "/swagger-ui/index.html",
                "/v3/api-docs/catalog",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html",
                "/actuator/health"
        };

        for (String path : bypassedPaths) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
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
    void validUserJwtWritesCurrentUserAndSecurityContext() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        CatalogJwtAuthenticationFilter filter = new CatalogJwtAuthenticationFilter(jwtTokenProvider, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/catalog/departments");
        request.addHeader("Authorization", "Bearer access-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = Jwts.claims().build();
        AtomicBoolean called = new AtomicBoolean(false);

        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("DOCTOR");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("DOCTOR"));
        when(jwtTokenProvider.getStaffId(claims)).thenReturn(10L);
        when(jwtTokenProvider.getDepartmentId(claims)).thenReturn(20L);
        when(jwtTokenProvider.getProfileId(claims)).thenReturn(30L);
        when(jwtTokenProvider.getTenant(claims)).thenReturn("default");
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(2L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(3L);

        filter.doFilter(request, response, (req, res) -> {
            called.set(true);
            assertThat(CurrentUserHolder.get().getAccountId()).isEqualTo(1L);
            assertThat(CurrentUserHolder.get().getProfileId()).isEqualTo(30L);
            assertThat(SecurityContextHolder.getContext().getAuthentication())
                    .isInstanceOf(CatalogAuthenticationToken.class);
        });

        assertThat(called).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void invalidUserJwtReturnsAuthRequired() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        CatalogJwtAuthenticationFilter filter = new CatalogJwtAuthenticationFilter(jwtTokenProvider, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/catalog/departments");
        request.addHeader("Authorization", "Bearer broken");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        when(jwtTokenProvider.parseClaims("broken")).thenThrow(new JwtException("invalid"));

        filter.doFilter(request, response, (req, res) -> called.set(true));

        assertThat(called).isFalse();
        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    private ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
