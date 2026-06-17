package com.neusoft.cloudclinic.gateway.ws;

import java.time.Instant;

public record SessionControlSession(Long accountId, String clientSessionId, String activeRole, String tenant,
        long permissionsVersion, long tokenVersion, Instant connectedAt, String traceId) {
}
