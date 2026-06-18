package com.neusoft.cloudclinic.prescription.infrastructure.pharmacy;

import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.prescription.dto.ApplyPharmacyPrescriptionPaidCommand;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PharmacyServiceClient {

    private static final String CALLER_SERVICE = "prescription-service";
    private static final String TARGET_SERVICE = "pharmacy-service";

    private final RestClient pharmacyRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public PharmacyServiceClient(@Qualifier("pharmacyRestClient") RestClient pharmacyRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.pharmacyRestClient = pharmacyRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public void applyPrescriptionPaid(ApplyPharmacyPrescriptionPaidCommand command) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "pharmacy.prescription-paid.apply", command.traceId(), null);
        pharmacyRestClient.post()
                .uri("/api/internal/pharmacy/prescription-paid-events")
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, command.traceId() == null ? "" : command.traceId())
                .header("Idempotency-Key", command.eventId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve()
                .toBodilessEntity();
    }
}
