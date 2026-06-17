package com.neusoft.cloudclinic.patient.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PatientAuthenticationTokenTest {

    @Test
    void constructorSetsPrincipalAndAuthenticated() {
        CurrentUserInfo user = user(Set.of("PATIENT"));
        PatientAuthenticationToken token = new PatientAuthenticationToken(user);

        assertThat(token.isAuthenticated()).isTrue();
        assertThat(token.getPrincipal()).isSameAs(user);
    }

    @Test
    void getCredentialsReturnsEmptyString() {
        assertThat(new PatientAuthenticationToken(user(Set.of("PATIENT"))).getCredentials()).isEqualTo("");
    }

    @Test
    void authoritiesMappedFromRoles() {
        assertThat(new PatientAuthenticationToken(user(Set.of("PATIENT", "ADMIN"))).getAuthorities())
                .extracting("authority")
                .contains("ROLE_PATIENT", "ROLE_ADMIN");
    }

    @Test
    void nullRolesYieldsNoAuthorities() {
        assertThat(new PatientAuthenticationToken(user(null)).getAuthorities()).isEmpty();
    }

    private CurrentUserInfo user(Set<String> roles) {
        return new CurrentUserInfo(1L, "PATIENT", roles, 100L, null, null, null, "default", 0L, 0L);
    }
}
