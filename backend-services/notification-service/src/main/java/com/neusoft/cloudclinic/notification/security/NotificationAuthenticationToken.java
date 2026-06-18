package com.neusoft.cloudclinic.notification.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

public final class NotificationAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public NotificationAuthenticationToken(CurrentUserInfo principal) {
        super(principal.getRoles() == null ? null : principal.getRoles().stream()
                .map(role -> (GrantedAuthority) () -> "ROLE_" + role)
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
