package com.neusoft.cloudclinic.gateway.auth;

import java.time.Instant;
import java.util.Set;

public record GatewayJwtClaims(Long accountId, String activeRole, Set<String> roles, Long patientId,
        Long staffId, Long departmentId, Long profileId, String tenant, long permissionsVersion,
        long tokenVersion, Instant expiresAt) {
}
