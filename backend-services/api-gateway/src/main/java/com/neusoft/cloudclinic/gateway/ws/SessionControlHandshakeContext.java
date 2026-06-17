package com.neusoft.cloudclinic.gateway.ws;

import com.neusoft.cloudclinic.gateway.auth.GatewayJwtClaims;

public record SessionControlHandshakeContext(GatewayJwtClaims claims, String rawToken, String clientSessionId,
        String traceId) {
}
