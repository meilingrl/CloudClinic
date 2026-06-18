package com.neusoft.cloudclinic.pharmacy.infrastructure.billing;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyBillingRefundRequest;
import com.neusoft.cloudclinic.pharmacy.dto.BillingRefundResponse;
import com.neusoft.cloudclinic.pharmacy.dto.BillingResult;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BillingServiceClient {

    private static final String CALLER_SERVICE = "pharmacy-service";
    private static final String TARGET_SERVICE = "billing-service";

    private final RestClient billingRestClient;
    private final ServiceTokenProvider serviceTokenProvider;

    public BillingServiceClient(@Qualifier("billingRestClient") RestClient billingRestClient,
            ServiceTokenProvider serviceTokenProvider) {
        this.billingRestClient = billingRestClient;
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public BillingRefundResponse applyRefund(Long chargeBillId, BigDecimal amount, String reason,
            String operatorId, String businessType, Long businessId, String idempotencyKey, String traceId) {
        String token = serviceTokenProvider.generateToken(CALLER_SERVICE, TARGET_SERVICE,
                "billing.refund.apply", traceId, null);
        BillingResult<BillingRefundResponse> result = billingRestClient.post()
                .uri("/api/internal/billing/charge-bills/{chargeBillId}/refunds", chargeBillId)
                .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + token)
                .header(SecurityConstants.X_TRACE_ID, traceId == null ? "" : traceId)
                .header("Idempotency-Key", idempotencyKey == null ? "" : idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ApplyBillingRefundRequest(amount, reason, operatorId, businessType, businessId))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        if (result == null || !"SUCCESS".equals(result.getCode()) || result.getData() == null) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "billing refund apply failed");
        }
        return result.getData();
    }
}
