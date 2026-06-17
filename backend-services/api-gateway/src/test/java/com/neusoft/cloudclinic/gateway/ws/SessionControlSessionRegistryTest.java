package com.neusoft.cloudclinic.gateway.ws;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SessionControlSessionRegistryTest {

    @Test
    @DisplayName("按 accountId/clientSessionId 注册、查询和注销")
    void registerFindUnregister() {
        SessionControlSessionRegistry registry = new SessionControlSessionRegistry();
        SessionControlSession session = new SessionControlSession(1L, "client-1", "DOCTOR",
                "tenant-a", 2L, 3L, Instant.now(), "trace-1");

        registry.register(session);

        assertThat(registry.size()).isEqualTo(1);
        assertThat(registry.find(1L, "client-1")).contains(session);
        assertThat(registry.findByAccountId(1L)).containsExactly(session);

        registry.unregister(1L, "client-1");

        assertThat(registry.size()).isZero();
    }
}
