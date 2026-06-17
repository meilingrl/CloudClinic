package com.neusoft.cloudclinic.auth.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.List;

public class CurrentUserAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public CurrentUserAuthenticationToken(CurrentUserInfo principal) {
        super(List.of());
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
}
