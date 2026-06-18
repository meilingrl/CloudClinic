package com.neusoft.cloudclinic.ai.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.neusoft.cloudclinic.ai.security.ServiceTokenGuard;
import com.neusoft.cloudclinic.common.application.EventOpsApplicationService;
import com.neusoft.cloudclinic.common.dto.OpsEventCommandRequest;
import com.neusoft.cloudclinic.common.dto.OpsEventRecordResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InternalAiOpsControllerTest {

    private EventOpsApplicationService eventOpsApplicationService;
    private ServiceTokenGuard serviceTokenGuard;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        eventOpsApplicationService = mock(EventOpsApplicationService.class);
        serviceTokenGuard = mock(ServiceTokenGuard.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new InternalAiOpsController(eventOpsApplicationService, serviceTokenGuard)).build();
    }

    @Test
    void listDelegatesToEventOpsService() throws Exception {
        when(eventOpsApplicationService.list("outbox"))
                .thenReturn(List.of(new OpsEventRecordResponse(1L, "OUTBOX_EVENT", "evt-1", "AiStreamCompletedEvent",
                        null, null, null, "Ai", "1", "NEW", 0, null, null, false, null, null, null, null,
                        null)));

        mockMvc.perform(get("/api/internal/ai/ops/outbox")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(eventOpsApplicationService).list("outbox");
    }

    @Test
    void replayDelegatesToEventOpsService() throws Exception {
        when(eventOpsApplicationService.replay("inbox", 9L,
                new OpsEventCommandRequest("ai-service", "retry", "ops", "tenant-a",
                        null, "handler-a", null, null)))
                .thenReturn(null);

        mockMvc.perform(post("/api/internal/ai/ops/inbox/9/replay")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serviceName": "ai-service",
                                  "reason": "retry",
                                  "operator": "ops",
                                  "tenant": "tenant-a",
                                  "handlerName": "handler-a"
                                }
                                """))
                .andExpect(status().isOk());

        verify(eventOpsApplicationService).replay("inbox", 9L,
                new OpsEventCommandRequest("ai-service", "retry", "ops", "tenant-a",
                        null, "handler-a", null, null));
    }
}
