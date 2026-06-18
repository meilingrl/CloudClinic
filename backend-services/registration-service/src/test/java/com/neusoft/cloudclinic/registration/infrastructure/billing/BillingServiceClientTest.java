package com.neusoft.cloudclinic.registration.infrastructure.billing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.common.config.JacksonConfig;
import com.neusoft.cloudclinic.registration.dto.CreateChargeBillCommand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BillingServiceClientTest {

    private MockRestServiceServer server;

    @AfterEach
    void verifyServer() {
        if (server != null) {
            server.verify();
        }
    }

    @Test
    void createRegistrationBillDegradesWhenBillingUnavailable() {
        RestClient restClient = RestClient.builder().baseUrl("http://127.0.0.1:9").build();
        BillingServiceClient client = new BillingServiceClient(restClient,
                new ServiceTokenProvider(properties()), new ObjectMapper());

        var result = client.createRegistrationBill(new CreateChargeBillCommand("REGISTRATION", 1L, 2L,
                BigDecimal.TEN, "挂号费", "k1"), "trace");

        assertThat(result.chargeBillId()).isNull();
        assertThat(result.created()).isFalse();
        assertThat(result.status()).isEqualTo("BILL_PENDING");
    }

    @Test
    void cancelUnpaidChargeBillCallsInternalBillingWithServiceToken() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://billing.test");
        server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();
        BillingServiceClient client = new BillingServiceClient(restClient,
                new ServiceTokenProvider(properties()), new JacksonConfig().objectMapper());
        server.expect(once(), requestTo("http://billing.test/api/internal/billing/charge-bills/99/cancel-unpaid"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Trace-Id", "trace-cancel"))
                .andRespond(withSuccess("""
                        {"code":"SUCCESS","data":{"chargeBillId":99,"status":"CANCELLED","cancelled":true}}
                        """, MediaType.APPLICATION_JSON));

        var result = client.cancelUnpaidChargeBill(99L, "patient changed", "trace-cancel");

        assertThat(result.chargeBillId()).isEqualTo(99L);
        assertThat(result.status()).isEqualTo("CANCELLED");
        assertThat(result.cancelled()).isTrue();
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("billing-client-test-secret-at-least-32-bytes");
        return properties;
    }
}
