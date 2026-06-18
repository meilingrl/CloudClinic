package com.neusoft.cloudclinic.billing.infrastructure.medicaltech;

import com.neusoft.cloudclinic.billing.dto.ApplyMedicalTechPaymentSucceededCommand;
import com.neusoft.cloudclinic.billing.dto.ApplyMedicalTechRefundTerminalCommand;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MedicalTechServiceClient {

    private static final String CALLER_SERVICE = "billing-service";
    private static final String TARGET_SERVICE = "medical-tech-service";

    private final RestClient medicalTechRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public MedicalTechServiceClient(@Qualifier("medicalTechRestClient") RestClient medicalTechRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.medicalTechRestClient = medicalTechRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void applyPaymentSucceeded(ApplyMedicalTechPaymentSucceededCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "medical-tech.task.apply-payment-succeeded", command.traceId(), null);
        medicalTechRestClient.post()
                .uri("/api/internal/medical-tech/payment-succeeded-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }

    public void applyRefundTerminal(ApplyMedicalTechRefundTerminalCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "medical-tech.refund.apply-terminal", command.traceId(), null);
        medicalTechRestClient.post()
                .uri("/api/internal/medical-tech/refund-terminal-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }
}
