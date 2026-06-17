package com.neusoft.cloudclinic.ops.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;

public class OpsAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public OpsAuthenticationToken(CurrentUserInfo principal) {
        super(null);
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
