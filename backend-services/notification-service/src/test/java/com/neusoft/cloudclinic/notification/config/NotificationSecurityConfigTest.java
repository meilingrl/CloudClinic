package com.neusoft.cloudclinic.notification.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import com.neusoft.cloudclinic.notification.security.CurrentUserHolderCleanupFilter;
import com.neusoft.cloudclinic.notification.security.NotificationJwtAuthenticationFilter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.Filter;
import java.util.List;
import java.util.Set;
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

@WebMvcTest(controllers = NotificationSecurityConfigTest.TestEndpoints.class)
@AutoConfigureMockMvc
@ContextConfiguration(classes = {
        NotificationSecurityConfig.class,
        NotificationSecurityConfigTest.MockConfig.class,
        NotificationSecurityConfigTest.TestEndpoints.class
})
class NotificationSecurityConfigTest {

    @Autowired
    private org.springframework.test.web.servlet.MockMvc mockMvc;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void externalNotificationEndpointWithoutTokenReturnsAuthRequired() throws Exception {
        mockMvc.perform(get("/api/notifications/pull"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"));
    }

    @Test
    void validBearerTokenReachesNotificationEndpointAndCleansCurrentUserContext() throws Exception {
        Claims claims = Jwts.claims().build();
        when(jwtTokenProvider.parseClaims("access-token")).thenReturn(claims);
        when(jwtTokenProvider.getAccountId(claims)).thenReturn(7L);
        when(jwtTokenProvider.getActiveRole(claims)).thenReturn("PATIENT");
        when(jwtTokenProvider.getRoles(claims)).thenReturn(Set.of("PATIENT"));
        when(jwtTokenProvider.getPatientId(claims)).thenReturn(70L);
        when(jwtTokenProvider.getTenant(claims)).thenReturn("default");
        when(jwtTokenProvider.getPermissionsVersion(claims)).thenReturn(0L);
        when(jwtTokenProvider.getTokenVersion(claims)).thenReturn(0L);

        mockMvc.perform(get("/api/notifications/context-state").header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("7:true"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));

        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void internalHealthDocumentationAndWebSocketEndpointsArePermitAll() throws Exception {
        for (String path : List.of(
                "/api/internal/notifications/events",
                "/ws/notifications",
                "/actuator/health",
                "/swagger-ui.html",
                "/v3/api-docs/notification-service",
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
    void securityFilterChainContainsNotificationJwtFilter() {
        List<Filter> filters = springSecurityFilterChain.getFilters("/api/notifications/pull");

        assertThat(filters)
                .anyMatch(NotificationJwtAuthenticationFilter.class::isInstance)
                .anyMatch(CurrentUserHolderCleanupFilter.class::isInstance)
                .noneMatch(UsernamePasswordAuthenticationFilter.class::isInstance)
                .noneMatch(BasicAuthenticationFilter.class::isInstance)
                .noneMatch(LogoutFilter.class::isInstance);
        assertThat(indexOf(filters, CurrentUserHolderCleanupFilter.class))
                .isLessThan(indexOf(filters, NotificationJwtAuthenticationFilter.class));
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

        @GetMapping("/api/notifications/pull")
        String pull() {
            return "pull";
        }

        @GetMapping("/api/notifications/context-state")
        String contextState() {
            return CurrentUserHolder.get().getAccountId() + ":"
                    + SecurityContextHolder.getContext().getAuthentication().isAuthenticated();
        }

        @GetMapping("/api/internal/notifications/events")
        String internalEvents() {
            return "events";
        }

        @GetMapping("/ws/notifications")
        String websocket() {
            return "ws";
        }

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping({
                "/swagger-ui.html",
                "/v3/api-docs/notification-service",
                "/doc.html",
                "/webjars/swagger-ui/swagger-ui.css",
                "/knife4j/doc.html"
        })
        String docs() {
            return "docs";
        }

        @GetMapping("/other")
        String other() {
            return "other";
        }
    }
}
