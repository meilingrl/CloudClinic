package com.neusoft.cloudclinic.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.auth.domain.AccountStatus;
import com.neusoft.cloudclinic.auth.domain.UserAccount;
import com.neusoft.cloudclinic.auth.repository.UserAccountRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthJwtAuthenticationFilterTest {

    @Test
    void missingTokenReturnsAuthRequired() throws Exception {
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                mock(JwtTokenProvider.class), mock(UserAccountRepository.class), objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    @Test
    void invalidTokenReturnsAuthRequired() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, mock(UserAccountRepository.class), objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenProvider.parseClaims("invalid")).thenThrow(new JwtException("invalid"));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    @Test
    void expiredTokenReturnsTokenExpired() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, mock(UserAccountRepository.class), objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer expired");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtTokenProvider.parseClaims("expired")).thenThrow(new ExpiredJwtException(null, null, "expired"));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.TOKEN_EXPIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("TOKEN_EXPIRED");
    }

    @Test
    void publicInternalDocumentationAndHealthPathsBypassJwtAuthentication() throws Exception {
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                mock(JwtTokenProvider.class), mock(UserAccountRepository.class), objectMapper());
        String[] bypassedPaths = {
                "/api/auth/login",
                "/api/auth/refresh",
                "/api/internal/auth/accounts/1/roles",
                "/swagger-ui.html",
                "/swagger-ui/index.html",
                "/v3/api-docs/auth-service",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html",
                "/actuator/health"
        };

        for (String path : bypassedPaths) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
            MockHttpServletResponse response = new MockHttpServletResponse();
            AtomicBoolean called = new AtomicBoolean(false);

            filter.doFilter(request, response, (req, res) -> called.set(true));

            assertThat(called)
                    .as("path %s should bypass user JWT authentication", path)
                    .isTrue();
            assertThat(response.getStatus())
                    .as("path %s should not be rejected by the user JWT filter", path)
                    .isEqualTo(200);
        }
    }

    @Test
    void missingAccountReturnsAuthRequired() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, userAccountRepository, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer access");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = claims();

        when(jwtTokenProvider.parseClaims("access")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.empty());

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
    }

    @Test
    void disabledAccountReturnsStateConflict() throws Exception {
        assertInactiveAccountReturnsStateConflict(AccountStatus.DISABLED);
    }

    @Test
    void lockedAccountReturnsStateConflict() throws Exception {
        assertInactiveAccountReturnsStateConflict(AccountStatus.LOCKED);
    }

    @Test
    void staleTokenVersionReturnsTokenRevoked() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, userAccountRepository, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer stale-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = claims();
        UserAccount account = activeAccount();
        account.setTokenVersion(2L);

        when(jwtTokenProvider.parseClaims("stale-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(1L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(account));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.TOKEN_REVOKED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("TOKEN_REVOKED");
    }

    @Test
    void stalePermissionsVersionReturnsPermissionVersionExpired() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, userAccountRepository, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/permissions");
        request.addHeader("Authorization", "Bearer stale-permissions");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = claims();
        UserAccount account = activeAccount();
        account.setPermissionsVersion(3L);

        when(jwtTokenProvider.parseClaims("stale-permissions")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(2L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(account));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.PERMISSION_VERSION_EXPIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("PERMISSION_VERSION_EXPIRED");
    }

    @Test
    void validTokenContinuesFilterChain() throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, userAccountRepository, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer access");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = claims();
        UserAccount account = activeAccount();
        AtomicBoolean called = new AtomicBoolean(false);
        FilterChain chain = (req, res) -> {
            called.set(true);
            assertThat(CurrentUserHolder.get().getAccountId()).isEqualTo(1L);
            assertThat(SecurityContextHolder.getContext().getAuthentication().isAuthenticated()).isTrue();
        };

        when(jwtTokenProvider.parseClaims("access")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("DOCTOR");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("DOCTOR"));
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(account));

        filter.doFilter(request, response, chain);

        assertThat(called).isTrue();
        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private void assertInactiveAccountReturnsStateConflict(AccountStatus accountStatus) throws Exception {
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
        AuthJwtAuthenticationFilter filter = new AuthJwtAuthenticationFilter(
                jwtTokenProvider, userAccountRepository, objectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/auth/me");
        request.addHeader("Authorization", "Bearer access");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Claims claims = claims();
        UserAccount account = activeAccount();
        account.setAccountStatus(accountStatus);

        when(jwtTokenProvider.parseClaims("access")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(account));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(ErrorCode.STATE_CONFLICT.httpStatus().value());
        assertThat(response.getContentAsString()).contains("STATE_CONFLICT");
    }

    private Claims claims() {
        return Jwts.claims()
                .add("accountId", 1L)
                .add("activeRole", "DOCTOR")
                .add("roles", Set.of("DOCTOR"))
                .add("permissionsVersion", 0L)
                .add("tokenVersion", 0L)
                .build();
    }

    private UserAccount activeAccount() {
        UserAccount account = new UserAccount();
        account.setAccountId(1L);
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setTokenVersion(0L);
        account.setPermissionsVersion(0L);
        return account;
    }

    private ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
