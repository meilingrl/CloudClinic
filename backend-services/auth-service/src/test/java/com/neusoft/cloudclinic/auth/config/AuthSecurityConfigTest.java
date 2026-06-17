package com.neusoft.cloudclinic.auth.config;

import com.neusoft.cloudclinic.auth.domain.AccountStatus;
import com.neusoft.cloudclinic.auth.domain.UserAccount;
import com.neusoft.cloudclinic.auth.repository.UserAccountRepository;
import com.neusoft.cloudclinic.auth.security.AuthJwtAuthenticationFilter;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthSecurityConfigTest.TestEndpoints.class)
@ContextConfiguration(classes = {
        AuthSecurityConfig.class,
        AuthSecurityConfigTest.TestEndpoints.class
})
class AuthSecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private UserAccountRepository userAccountRepository;

    @Test
    void publicAndInternalEndpointsArePermitAllAndCsrfIsDisabled() throws Exception {
        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isOk())
                .andExpect(content().string("login"));

        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isOk())
                .andExpect(content().string("refresh"));

        mockMvc.perform(post("/api/internal/auth/accounts/1/disable"))
                .andExpect(status().isOk())
                .andExpect(content().string("internal:1"));
    }

    @Test
    void protectedAuthEndpointWithoutTokenReturnsAuthRequiredFromJwtFilter() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"));
    }

    @Test
    void validBearerTokenIsAuthenticatedByJwtFilterAndReachesProtectedEndpoint() throws Exception {
        Claims claims = claims();
        UserAccount account = activeAccount();

        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("DOCTOR");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("DOCTOR"));
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);
        when(userAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(account));

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("me"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));
    }

    @Test
    void otherRequestsRequireAuthenticationAndInteractiveLoginMechanismsAreDisabled() throws Exception {
        mockMvc.perform(get("/other").header("Authorization", "Basic abc"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"))
                .andExpect(header().doesNotExist("WWW-Authenticate"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"))
                .andExpect(header().doesNotExist("Location"));

        mockMvc.perform(post("/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"))
                .andExpect(header().doesNotExist("Location"));
    }

    @Test
    void securityFilterChainContainsJwtFilterAndOmitsDisabledLoginFilters() {
        assertThat(springSecurityFilterChain.getFilters("/api/auth/me"))
                .anyMatch(AuthJwtAuthenticationFilter.class::isInstance)
                .noneMatch(UsernamePasswordAuthenticationFilter.class::isInstance)
                .noneMatch(BasicAuthenticationFilter.class::isInstance)
                .noneMatch(LogoutFilter.class::isInstance);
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

    @RestController
    static class TestEndpoints {

        @PostMapping("/api/auth/login")
        String login() {
            return "login";
        }

        @PostMapping("/api/auth/refresh")
        String refresh() {
            return "refresh";
        }

        @GetMapping("/api/auth/me")
        String me() {
            return "me";
        }

        @PostMapping("/api/internal/auth/accounts/{accountId}/disable")
        String internal(@PathVariable Long accountId) {
            return "internal:" + accountId;
        }

        @GetMapping("/other")
        String other() {
            return "other";
        }
    }
}
