package com.neusoft.cloudclinic.patient.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;

public final class PatientAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public PatientAuthenticationToken(CurrentUserInfo principal) {
        super(principal.getRoles() == null ? null : principal.getRoles().stream()
                .map(role -> (org.springframework.security.core.GrantedAuthority) () -> "ROLE_" + role)
                .toList());
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public CurrentUserInfo getPrincipal() {
        return principal;
    }
}
