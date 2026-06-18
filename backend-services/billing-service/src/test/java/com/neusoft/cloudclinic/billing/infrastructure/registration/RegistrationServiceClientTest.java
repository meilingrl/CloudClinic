package com.neusoft.cloudclinic.billing.infrastructure.registration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.neusoft.cloudclinic.billing.dto.ApplyRegistrationPaymentSucceededCommand;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RegistrationServiceClientTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());

    @Test
    void applyPaymentSucceededSendsServiceTokenTraceIdempotencyAndBody() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://registration-service:8106");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RegistrationServiceClient client = new RegistrationServiceClient(builder.build(), provider);

        server.expect(once(), requestTo(
                        "http://registration-service:8106/api/internal/registration/payments/succeeded"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-17"))
                .andExpect(header("Idempotency-Key", "payment-event-1"))
                .andExpect(request -> assertServiceToken(request.getHeaders()))
                .andExpect(jsonPath("$.eventId").value("payment-event-1"))
                .andExpect(jsonPath("$.registrationId").value(11))
                .andExpect(jsonPath("$.chargeBillId").value(701))
                .andExpect(jsonPath("$.paymentRecordId").value(801))
                .andExpect(jsonPath("$.traceId").value("trace-17"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\"}", MediaType.APPLICATION_JSON));

        client.applyPaymentSucceeded(new ApplyRegistrationPaymentSucceededCommand(
                "payment-event-1", 11L, 701L, 801L, "trace-17"));

        server.verify();
    }

    private void assertServiceToken(HttpHeaders headers) throws IOException {
        String auth = headers.getFirst(SecurityConstants.AUTHORIZATION_HEADER);
        assertThat(auth).startsWith(SecurityConstants.BEARER_PREFIX);
        Claims claims = provider.parseAndValidate(
                auth.substring(SecurityConstants.BEARER_PREFIX.length()), "registration-service").getPayload();
        assertThat(claims.getSubject()).isEqualTo("billing-service");
        assertThat(claims.get("scope", String.class)).isEqualTo("registration.payment.apply");
        assertThat(claims.get("traceId", String.class)).isEqualTo("trace-17");
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        return properties;
    }
}
