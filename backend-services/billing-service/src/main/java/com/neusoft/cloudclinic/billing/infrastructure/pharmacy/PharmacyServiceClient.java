package com.neusoft.cloudclinic.billing.infrastructure.pharmacy;

import com.neusoft.cloudclinic.billing.dto.ApplyPharmacyRefundTerminalCommand;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PharmacyServiceClient {

    private static final String CALLER_SERVICE = "billing-service";
    private static final String TARGET_SERVICE = "pharmacy-service";

    private final RestClient pharmacyRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public PharmacyServiceClient(@Qualifier("pharmacyRestClient") RestClient pharmacyRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.pharmacyRestClient = pharmacyRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void applyRefundTerminal(ApplyPharmacyRefundTerminalCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "pharmacy.refund.apply-terminal", command.traceId(), null);
        pharmacyRestClient.post()
                .uri("/api/internal/pharmacy/refund-terminal-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }
}
