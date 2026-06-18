package com.neusoft.cloudclinic.catalog.controller;

import com.neusoft.cloudclinic.catalog.application.ScheduleApplicationService;
import com.neusoft.cloudclinic.catalog.dto.ReservePreviewResponse;
import com.neusoft.cloudclinic.catalog.dto.ReserveScheduleResponse;
import com.neusoft.cloudclinic.catalog.security.ServiceTokenGuard;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InternalScheduleControllerTest {

    private static final String TRACE_ID = "trace-1";

    private final ScheduleApplicationService applicationService = mock(ScheduleApplicationService.class);
    private final ServiceTokenGuard serviceTokenGuard = mock(ServiceTokenGuard.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new InternalScheduleController(applicationService, serviceTokenGuard))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void reservePreviewUsesServiceTokenGuardAndDoesNotRequireUserJwt() throws Exception {
        Claims claims = mock(Claims.class);
        when(serviceTokenGuard.requireScope("Bearer service-token", "catalog.schedule.reserve-preview", TRACE_ID))
                .thenReturn(claims);
        when(applicationService.reservePreview(org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ReservePreviewResponse(true, null, null, null, null));

        mockMvc.perform(post("/api/internal/catalog/schedules/1/reserve-preview")
                        .header("Authorization", "Bearer service-token")
                        .header("X-Trace-Id", TRACE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":100,\"tenant\":\"default\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.available").value(true));

        verify(serviceTokenGuard).requireScope("Bearer service-token", "catalog.schedule.reserve-preview", TRACE_ID);
    }

    @Test
    void reserveUsesServiceTokenGuardAndReturnsReservedResult() throws Exception {
        Claims claims = mock(Claims.class);
        when(serviceTokenGuard.requireScope("Bearer service-token", "catalog.schedule.reserve", TRACE_ID))
                .thenReturn(claims);
        when(applicationService.reserve(org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ReserveScheduleResponse(true, null, null, null, null));

        mockMvc.perform(post("/api/internal/catalog/schedules/1/reserve")
                        .header("Authorization", "Bearer service-token")
                        .header("X-Trace-Id", TRACE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":100,\"tenant\":\"default\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.reserved").value(true));

        verify(serviceTokenGuard).requireScope("Bearer service-token", "catalog.schedule.reserve", TRACE_ID);
    }

    @Test
    void missingAuthorizationStillCallsServiceTokenGuardAndReturnsServiceAuthRequired() throws Exception {
        when(serviceTokenGuard.requireScope(null, "catalog.schedule.reserve-preview", null))
                .thenThrow(new BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED));

        mockMvc.perform(post("/api/internal/catalog/schedules/1/reserve-preview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":100,\"tenant\":\"default\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SERVICE_AUTH_REQUIRED"));

        verify(serviceTokenGuard).requireScope(null, "catalog.schedule.reserve-preview", null);
    }

    @Test
    void insufficientServiceScopeReturnsServiceScopeDenied() throws Exception {
        when(serviceTokenGuard.requireScope("Bearer service-token", "catalog.schedule.reserve-preview", TRACE_ID))
                .thenThrow(new BusinessException(ErrorCode.SERVICE_SCOPE_DENIED));

        mockMvc.perform(post("/api/internal/catalog/schedules/1/reserve-preview")
                        .header("Authorization", "Bearer service-token")
                        .header("X-Trace-Id", TRACE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patientId\":100,\"tenant\":\"default\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("SERVICE_SCOPE_DENIED"));
    }
}
