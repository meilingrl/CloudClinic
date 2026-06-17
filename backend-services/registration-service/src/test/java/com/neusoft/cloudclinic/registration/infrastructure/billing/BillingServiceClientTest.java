package com.neusoft.cloudclinic.registration.infrastructure.billing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.registration.dto.CreateChargeBillCommand;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BillingServiceClientTest {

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

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("billing-client-test-secret-at-least-32-bytes");
        return properties;
    }
}
