package com.neusoft.cloudclinic.registration.infrastructure.patient;

import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PatientServiceClient {

    private static final String CALLER_SERVICE = "registration-service";
    private static final String TARGET_SERVICE = "patient-service";
    private final RestClient patientRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public PatientServiceClient(@Qualifier("patientRestClient") RestClient patientRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.patientRestClient = patientRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void bindPreConsultationToRegistration(Long sessionId, Long registrationId, String traceId) {
        if (sessionId == null) {
            return;
        }
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "patient.preconsultation.bind", traceId, null);
        try {
            patientRestClient.post()
                    .uri("/api/internal/patient/pre-consultations/bind-registration")
                    .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                    .header(SecurityConstants.X_TRACE_ID, traceId == null ? "" : traceId)
                    .body(new BindPreConsultationCommand(sessionId, registrationId, null))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            // Binding is a read-model collaboration. Registration remains valid and outbox events allow retry tooling.
        }
    }

    public record BindPreConsultationCommand(Long sessionId, Long registrationId, Long visitCaseId) {
    }
}
