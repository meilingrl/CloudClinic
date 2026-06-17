package com.neusoft.cloudclinic.catalog.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public final class CatalogAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public CatalogAuthenticationToken(CurrentUserInfo principal) {
        super(toAuthorities(principal));
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public CurrentUserInfo getPrincipal() {
        return principal;
    }

    private static List<SimpleGrantedAuthority> toAuthorities(CurrentUserInfo principal) {
        if (principal == null || principal.getRoles() == null) {
            return List.of();
        }
        return principal.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
