package com.neusoft.cloudclinic.ops.dto;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import io.jsonwebtoken.Claims;

public record OpsActorContext(
        String actorType,
        String operatorId,
        String operatorRole,
        String tenant) {

    public static OpsActorContext fromCurrentUser(CurrentUserInfo currentUser) {
        if (currentUser == null) {
            return new OpsActorContext("UNKNOWN", null, null, null);
        }
        return new OpsActorContext("ACCOUNT",
                currentUser.getAccountId() == null ? null : String.valueOf(currentUser.getAccountId()),
                currentUser.getActiveRole(),
                currentUser.getTenant());
    }

    public static OpsActorContext fromClaims(Claims claims, String tenant) {
        if (claims == null) {
            return new OpsActorContext("SERVICE", null, null, tenant);
        }
        return new OpsActorContext("SERVICE", claims.getSubject(), claims.get("scope", String.class), tenant);
    }
}
