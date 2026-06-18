package com.neusoft.cloudclinic.pharmacy.infrastructure.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class BillingServiceClientTest {

    @Test
    void applyRefundSendsServiceTokenIdempotencyAndPharmacyReturnBusiness() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://billing-service:8109");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BillingServiceClient client = new BillingServiceClient(builder.build(), provider());

        server.expect(once(), requestTo(
                        "http://billing-service:8109/api/internal/billing/charge-bills/71021/refunds"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-return-701"))
                .andExpect(header("Idempotency-Key", "pharmacy-return-701"))
                .andExpect(jsonPath("$.amount").value(28.00))
                .andExpect(jsonPath("$.reason").value("患者退药"))
                .andExpect(jsonPath("$.operatorId").value("401"))
                .andExpect(jsonPath("$.businessType").value("PHARMACY_RETURN"))
                .andExpect(jsonPath("$.businessId").value(701))
                .andRespond(withSuccess("""
                        {"code":"SUCCESS","data":{"id":91031,"refundNo":"RF91031","chargeBillId":71021,"paymentRecordId":81021,"businessType":"PHARMACY_RETURN","businessId":701,"patientId":1001,"amount":28.00,"status":"APPLIED"}}
                        """, MediaType.APPLICATION_JSON));

        var response = client.applyRefund(71021L, new BigDecimal("28.00"), "患者退药", "401",
                "PHARMACY_RETURN", 701L, "pharmacy-return-701", "trace-return-701");

        assertThat(response.id()).isEqualTo(91031L);
        assertThat(response.businessType()).isEqualTo("PHARMACY_RETURN");
        assertThat(response.businessId()).isEqualTo(701L);
        server.verify();
    }

    private ServiceTokenProvider provider() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        return new ServiceTokenProvider(properties);
    }
}
