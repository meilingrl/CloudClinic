package com.neusoft.cloudclinic.registration.security;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.List;

public class RegistrationAuthenticationToken extends AbstractAuthenticationToken {

    private final CurrentUserInfo currentUser;

    public RegistrationAuthenticationToken(CurrentUserInfo currentUser) {
        super(List.of());
        this.currentUser = currentUser;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public Object getPrincipal() {
        return currentUser;
    }
}
