package com.neusoft.cloudclinic.billing.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.billing.security.BillingJwtAuthenticationFilter;
import com.neusoft.cloudclinic.billing.security.CurrentUserHolderCleanupFilter;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BillingSecurityConfigTest.TestEndpoints.class)
@AutoConfigureMockMvc
@ContextConfiguration(classes = {
        BillingSecurityConfig.class,
        BillingSecurityConfigTest.MockConfig.class,
        BillingSecurityConfigTest.TestEndpoints.class
})
class BillingSecurityConfigTest {

    @Autowired
    private org.springframework.test.web.servlet.MockMvc mockMvc;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void publicBillingEndpointWithoutTokenReturnsAuthRequired() throws Exception {
        mockMvc.perform(get("/api/billing/charge-bills"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"));
    }

    @Test
    void validBearerTokenReachesBillingEndpointAndCleansCurrentUserContext() throws Exception {
        Claims claims = Jwts.claims().build();
        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(1L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("PATIENT");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("PATIENT"));
        when(jwtTokenProvider.getPatientId(claims)).thenReturn(7L);
        when(jwtTokenProvider.getTenant(claims)).thenReturn("default");
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);

        mockMvc.perform(get("/api/billing/context-state").header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("1:true"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));

        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void internalAndHealthEndpointsArePermitAll() throws Exception {
        mockMvc.perform(get("/api/internal/billing/ping"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void documentationEndpointsArePermitAllAndBypassJwtParsing() throws Exception {
        for (String path : List.of(
                "/swagger-ui.html",
                "/v3/api-docs/billing-service",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html")) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk());
        }

        verify(jwtTokenProvider, never()).parseClaims(anyString());
    }

    @Test
    void otherRequestsRequireAuthenticationAndInteractiveLoginIsDisabled() throws Exception {
        mockMvc.perform(get("/other"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"))
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(header().doesNotExist("Location"));
    }

    @Test
    void securityFilterChainContainsBillingJwtFilter() {
        List<Filter> filters = springSecurityFilterChain.getFilters("/api/billing/charge-bills");

        assertThat(filters)
                .anyMatch(BillingJwtAuthenticationFilter.class::isInstance)
                .anyMatch(CurrentUserHolderCleanupFilter.class::isInstance)
                .noneMatch(UsernamePasswordAuthenticationFilter.class::isInstance)
                .noneMatch(BasicAuthenticationFilter.class::isInstance)
                .noneMatch(LogoutFilter.class::isInstance);
        assertThat(indexOf(filters, CurrentUserHolderCleanupFilter.class))
                .isLessThan(indexOf(filters, BillingJwtAuthenticationFilter.class));
    }

    private static int indexOf(List<Filter> filters, Class<?> filterType) {
        for (int i = 0; i < filters.size(); i++) {
            if (filterType.isInstance(filters.get(i))) {
                return i;
            }
        }
        return -1;
    }

    @TestConfiguration
    static class MockConfig {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().registerModule(new JavaTimeModule());
        }
    }

    @RestController
    static class TestEndpoints {

        @GetMapping("/api/billing/charge-bills")
        String chargeBills() {
            return "charge-bills";
        }

        @GetMapping("/api/billing/context-state")
        String contextState() {
            return CurrentUserHolder.get().getAccountId() + ":"
                    + SecurityContextHolder.getContext().getAuthentication().isAuthenticated();
        }

        @GetMapping("/api/internal/billing/ping")
        String internalPing() {
            return "pong";
        }

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping("/other")
        String other() {
            return "other";
        }

        @GetMapping({
                "/swagger-ui.html",
                "/v3/api-docs/billing-service",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html"
        })
        String docs() {
            return "docs";
        }
    }
}
