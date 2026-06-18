package com.neusoft.cloudclinic.billing.infrastructure.treatment;

import com.neusoft.cloudclinic.billing.dto.ApplyTreatmentPaymentSucceededCommand;
import com.neusoft.cloudclinic.billing.dto.ApplyTreatmentRefundTerminalCommand;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TreatmentServiceClient {

    private static final String CALLER_SERVICE = "billing-service";
    private static final String TARGET_SERVICE = "treatment-service";

    private final RestClient treatmentRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public TreatmentServiceClient(@Qualifier("treatmentRestClient") RestClient treatmentRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.treatmentRestClient = treatmentRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void applyPaymentSucceeded(ApplyTreatmentPaymentSucceededCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "treatment.task.apply-payment-succeeded", command.traceId(), null);
        treatmentRestClient.post()
                .uri("/api/internal/treatment/payment-succeeded-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }

    public void applyRefundTerminal(ApplyTreatmentRefundTerminalCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "treatment.refund.apply-terminal", command.traceId(), null);
        treatmentRestClient.post()
                .uri("/api/internal/treatment/refund-terminal-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }
}
