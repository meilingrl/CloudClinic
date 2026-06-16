package com.neusoft.cloudclinic.common.security;

import java.time.Instant;
import java.util.Set;

public record CurrentUser(
        Long accountId,
        Long profileId,
        Long patientId,
        Long staffId,
        Long departmentId,
        String activeRole,
        Set<String> roles,
        Instant expiresAt
) {

    public CurrentUser {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public static CurrentUser anonymous() {
        return new CurrentUser(null, null, null, null, null, null, Set.of(), null);
    }

    public boolean hasRole(String role) {
        return role != null && roles.contains(role);
    }

    public boolean isAuthenticated() {
        return accountId != null;
    }
}
