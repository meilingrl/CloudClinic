package com.neusoft.cloudclinic.notification.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.neusoft.cloudclinic.common.application.EventOpsApplicationService;
import com.neusoft.cloudclinic.common.domain.ArchiveImpact;
import com.neusoft.cloudclinic.common.dto.OpsEventCommandRequest;
import com.neusoft.cloudclinic.notification.security.ServiceTokenGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InternalNotificationOpsControllerTest {

    private EventOpsApplicationService eventOpsApplicationService;
    private ServiceTokenGuard serviceTokenGuard;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        eventOpsApplicationService = mock(EventOpsApplicationService.class);
        serviceTokenGuard = mock(ServiceTokenGuard.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new InternalNotificationOpsController(eventOpsApplicationService, serviceTokenGuard)).build();
    }

    @Test
    void skipDelegatesToEventOpsService() throws Exception {
        when(eventOpsApplicationService.skip("outbox", 18L,
                new OpsEventCommandRequest("notification-service", "skip", "ops", "tenant-a",
                        "notification-service", "notification.high-risk", ArchiveImpact.BLOCKING_ACCEPTED,
                        "notify duplicate"))).thenReturn(null);

        mockMvc.perform(post("/api/internal/notification/ops/outbox/18/skip")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serviceName": "notification-service",
                                  "reason": "skip",
                                  "operator": "ops",
                                  "tenant": "tenant-a",
                                  "subscriberService": "notification-service",
                                  "handlerName": "notification.high-risk",
                                  "archiveImpact": "BLOCKING_ACCEPTED",
                                  "skipReason": "notify duplicate"
                                }
                                """))
                .andExpect(status().isOk());

        verify(eventOpsApplicationService).skip("outbox", 18L,
                new OpsEventCommandRequest("notification-service", "skip", "ops", "tenant-a",
                        "notification-service", "notification.high-risk", ArchiveImpact.BLOCKING_ACCEPTED,
                        "notify duplicate"));
    }
}
