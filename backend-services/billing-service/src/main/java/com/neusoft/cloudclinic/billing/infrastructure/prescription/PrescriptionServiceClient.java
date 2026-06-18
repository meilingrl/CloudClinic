package com.neusoft.cloudclinic.billing.infrastructure.prescription;

import com.neusoft.cloudclinic.billing.dto.ApplyPrescriptionPaymentSucceededCommand;
import com.neusoft.cloudclinic.billing.dto.ApplyPrescriptionRefundTerminalCommand;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PrescriptionServiceClient {

    private static final String CALLER_SERVICE = "billing-service";
    private static final String TARGET_SERVICE = "prescription-service";

    private final RestClient prescriptionRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public PrescriptionServiceClient(@Qualifier("prescriptionRestClient") RestClient prescriptionRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.prescriptionRestClient = prescriptionRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void applyPaymentSucceeded(ApplyPrescriptionPaymentSucceededCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "prescription.payment.apply-succeeded", command.traceId(), null);
        prescriptionRestClient.post()
                .uri("/api/internal/prescription/payment-succeeded-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }

    public void applyRefundTerminal(ApplyPrescriptionRefundTerminalCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "prescription.refund.apply-terminal", command.traceId(), null);
        prescriptionRestClient.post()
                .uri("/api/internal/prescription/refund-terminal-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }
}
