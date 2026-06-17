package com.neusoft.cloudclinic.patient.security;

import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentUserHolderCleanupFilterTest {

    private static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
            1L, "PATIENT", Set.of("PATIENT"), 100L, null, null, null, "default", 0L, 0L);

    private final CurrentUserHolderCleanupFilter filter = new CurrentUserHolderCleanupFilter();

    @AfterEach
    void clear() {
        CurrentUserHolder.clear();
        SecurityContextHolder.clearContext();
    }

    @Test
    void cleanupClearsCurrentUserHolderAfterNormalProcessing() throws Exception {
        CurrentUserHolder.set(TEST_USER);

        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                (request, response) -> assertThat(CurrentUserHolder.get()).isNotNull());

        assertThat(CurrentUserHolder.get()).isNull();
    }

    @Test
    void cleanupClearsSecurityContextHolderAfterNormalProcessing() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new PatientAuthenticationToken(TEST_USER));

        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), (request, response) -> { });

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void cleanupClearsEvenWhenFilterChainThrows() {
        CurrentUserHolder.set(TEST_USER);
        SecurityContextHolder.getContext().setAuthentication(new PatientAuthenticationToken(TEST_USER));

        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                (request, response) -> { throw new RuntimeException("boom"); }))
                .isInstanceOf(RuntimeException.class);
        assertThat(CurrentUserHolder.get()).isNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
