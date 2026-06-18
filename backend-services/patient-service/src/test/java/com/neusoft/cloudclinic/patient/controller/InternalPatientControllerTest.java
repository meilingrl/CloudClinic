package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.api.Result;
import com.neusoft.cloudclinic.patient.application.PreConsultationApplicationService;
import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.PreConsultationStatus;
import com.neusoft.cloudclinic.patient.domain.TriageUrgency;
import com.neusoft.cloudclinic.patient.dto.InternalDoctorInitialSummaryResponse;
import com.neusoft.cloudclinic.patient.dto.PreConsultationSessionResponse;
import com.neusoft.cloudclinic.patient.security.ServiceTokenGuard;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalPatientController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        InternalPatientController.class,
        GlobalExceptionHandler.class,
        InternalPatientControllerTest.MissingHeaderAdvice.class
})
class InternalPatientControllerTest {

    private static final String TRACE_ID = "trace-1";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PreConsultationApplicationService preConsultationApplicationService;

    @MockBean
    private ServiceTokenGuard serviceTokenGuard;

    @Test
    void bindRegistrationRequiresServiceTokenGuard() throws Exception {
        when(serviceTokenGuard.requireScope("Bearer svc-token", "patient.preconsultation.bind", TRACE_ID))
                .thenReturn(claims("registration-service"));
        when(preConsultationApplicationService.bindRegistration(any(), eq("registration-service")))
                .thenReturn(session());

        mockMvc.perform(post("/api/internal/patient/pre-consultations/bind-registration")
                        .header("Authorization", "Bearer svc-token")
                        .header("X-Trace-Id", TRACE_ID)
                        .contentType("application/json")
                        .content("{\"sessionId\":1,\"registrationId\":100}"))
                .andExpect(status().isOk());

        verify(serviceTokenGuard).requireScope("Bearer svc-token", "patient.preconsultation.bind", TRACE_ID);
    }

    @Test
    void bindRegistrationRejectsMissingAuthorization() throws Exception {
        mockMvc.perform(post("/api/internal/patient/pre-consultations/bind-registration")
                        .contentType("application/json")
                        .content("{\"sessionId\":1,\"registrationId\":100}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bindVisitRequiresServiceTokenGuard() throws Exception {
        when(serviceTokenGuard.requireScope("Bearer svc-token", "patient.preconsultation.bind", TRACE_ID))
                .thenReturn(claims("registration-service"));
        when(preConsultationApplicationService.bindVisit(any(), eq("registration-service"))).thenReturn(session());

        mockMvc.perform(post("/api/internal/patient/pre-consultations/bind-visit")
                        .header("Authorization", "Bearer svc-token")
                        .header("X-Trace-Id", TRACE_ID)
                        .contentType("application/json")
                        .content("{\"sessionId\":1,\"visitCaseId\":200}"))
                .andExpect(status().isOk());

        verify(serviceTokenGuard).requireScope("Bearer svc-token", "patient.preconsultation.bind", TRACE_ID);
    }

    @Test
    void getSummaryByRegistrationRequiresSummaryReadScope() throws Exception {
        when(serviceTokenGuard.requireScope("Bearer svc-token", "patient.summary.read", TRACE_ID))
                .thenReturn(claims("doctor"));
        when(preConsultationApplicationService.getDoctorInitialSummaryByRegistration(100L))
                .thenReturn(summary());

        mockMvc.perform(get("/api/internal/patient/pre-consultations/registrations/100/summary")
                        .header("Authorization", "Bearer svc-token")
                        .header("X-Trace-Id", TRACE_ID))
                .andExpect(status().isOk());

        verify(serviceTokenGuard).requireScope("Bearer svc-token", "patient.summary.read", TRACE_ID);
    }

    @Test
    void getSummaryByVisitCaseRequiresSummaryReadScope() throws Exception {
        when(serviceTokenGuard.requireScope("Bearer svc-token", "patient.summary.read", TRACE_ID))
                .thenReturn(claims("doctor"));
        when(preConsultationApplicationService.getDoctorInitialSummaryByVisitCase(200L))
                .thenReturn(summary());

        mockMvc.perform(get("/api/internal/patient/pre-consultations/visit-cases/200/summary")
                        .header("Authorization", "Bearer svc-token")
                        .header("X-Trace-Id", TRACE_ID))
                .andExpect(status().isOk());

        verify(serviceTokenGuard).requireScope("Bearer svc-token", "patient.summary.read", TRACE_ID);
    }

    private Claims claims(String subject) {
        return Jwts.claims().subject(subject).build();
    }

    private PreConsultationSessionResponse session() {
        return new PreConsultationSessionResponse(1L, "PCS001", 100L, PreConsultationStatus.BOUND_REGISTRATION,
                "头痛", null, null, null, "summary", "v1", AiCallStatus.DEGRADED,
                null, null, 100L, null, List.of(), null);
    }

    private InternalDoctorInitialSummaryResponse summary() {
        return new InternalDoctorInitialSummaryResponse(1L, 100L, null, "头痛", "summary",
                "summary", "rag", TriageUrgency.MEDIUM, null);
    }

    @Order(Ordered.HIGHEST_PRECEDENCE)
    @RestControllerAdvice
    static class MissingHeaderAdvice {
        @ExceptionHandler(MissingRequestHeaderException.class)
        ResponseEntity<Result<Void>> handleMissingRequestHeader() {
            return ResponseEntity.badRequest().body(Result.failure(ErrorCode.VALIDATION_FAILED));
        }
    }
}
