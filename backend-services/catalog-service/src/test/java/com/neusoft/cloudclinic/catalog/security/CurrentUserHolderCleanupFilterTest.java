package com.neusoft.cloudclinic.catalog.security;

import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentUserHolderCleanupFilterTest {

    @AfterEach
    void clearSecurityContext() {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void clearsBeforeAndAfterSuccessfulRequest() throws Exception {
        CurrentUserHolder.set(currentUser(1L));
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("old", "n/a"));
        CurrentUserHolderCleanupFilter filter = new CurrentUserHolderCleanupFilter();

        filter.doFilter(new MockHttpServletRequest("GET", "/api/internal/catalog/health"),
                new MockHttpServletResponse(),
                (request, response) -> {
                    assertThat(CurrentUserHolder.get()).isNull();
                    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
                    CurrentUserHolder.set(currentUser(2L));
                    SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("new", "n/a"));
                });

        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void clearsAfterExceptionPath() {
        CurrentUserHolderCleanupFilter filter = new CurrentUserHolderCleanupFilter();

        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest("GET", "/api/catalog/departments"),
                new MockHttpServletResponse(),
                (request, response) -> {
                    CurrentUserHolder.set(currentUser(2L));
                    SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("new", "n/a"));
                    throw new ServletException("boom");
                }))
                .isInstanceOf(ServletException.class);

        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private CurrentUserInfo currentUser(Long accountId) {
        return new CurrentUserInfo(accountId, "DOCTOR", Set.of("DOCTOR"), null,
                10L, 20L, 30L, "default", 0L, 0L);
    }
}
