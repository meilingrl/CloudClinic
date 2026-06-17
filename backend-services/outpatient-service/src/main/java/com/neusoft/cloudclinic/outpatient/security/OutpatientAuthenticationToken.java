package com.neusoft.cloudclinic.outpatient.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;

public class OutpatientAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo principal;

    public OutpatientAuthenticationToken(CurrentUserInfo principal) {
        super(List.of());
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
