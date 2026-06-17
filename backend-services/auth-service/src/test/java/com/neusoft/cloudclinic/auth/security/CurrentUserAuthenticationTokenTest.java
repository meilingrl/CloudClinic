package com.neusoft.cloudclinic.auth.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CurrentUserAuthenticationTokenTest {

    @Test
    void wrapsCurrentUserAsAuthenticatedPrincipalWithoutCredentials() {
        CurrentUserInfo currentUser = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                null, 10L, 20L, 30L, "default", 2L, 3L);

        CurrentUserAuthenticationToken token = new CurrentUserAuthenticationToken(currentUser);

        assertThat(token.isAuthenticated()).isTrue();
        assertThat(token.getPrincipal()).isSameAs(currentUser);
        assertThat(token.getCredentials()).isNull();
        assertThat(token.getAuthorities()).isEmpty();
    }
}
