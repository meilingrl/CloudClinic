package com.neusoft.cloudclinic.medicalrecord.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.neusoft.cloudclinic.common.application.EventOpsApplicationService;
import com.neusoft.cloudclinic.common.dto.OpsEventRecordResponse;
import com.neusoft.cloudclinic.medicalrecord.security.ServiceTokenGuard;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InternalMedicalRecordOpsControllerTest {

    private EventOpsApplicationService eventOpsApplicationService;
    private ServiceTokenGuard serviceTokenGuard;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        eventOpsApplicationService = mock(EventOpsApplicationService.class);
        serviceTokenGuard = mock(ServiceTokenGuard.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new InternalMedicalRecordOpsController(eventOpsApplicationService, serviceTokenGuard)).build();
    }

    @Test
    void listDelegatesToEventOpsService() throws Exception {
        when(eventOpsApplicationService.list("dead-letters"))
                .thenReturn(List.of(new OpsEventRecordResponse(1L, "INBOX_EVENT", "evt-1", "AiStreamCompletedEvent",
                        null, "medical-record.ai-stream-completed", "ai-service", null, "1", "DEAD_LETTERED", 1,
                        "failed", "trace-1", false, null, null, null, null, null)));

        mockMvc.perform(get("/api/internal/medical-record/ops/dead-letters")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(eventOpsApplicationService).list("dead-letters");
    }
}
