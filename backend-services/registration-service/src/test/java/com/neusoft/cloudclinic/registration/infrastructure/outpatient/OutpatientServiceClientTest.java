package com.neusoft.cloudclinic.registration.infrastructure.outpatient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.config.JacksonConfig;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import com.neusoft.cloudclinic.registration.dto.ApplyOutpatientRegistrationPaidCommand;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OutpatientServiceClientTest {

    private final ServiceTokenProvider provider = new ServiceTokenProvider(properties());

    @Test
    void applyRegistrationPaidSendsServiceTokenTraceIdempotencyAndBody() {
        RestClient.Builder builder = restClientBuilder("http://outpatient-service:8107");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OutpatientServiceClient client = new OutpatientServiceClient(builder.build(), provider);

        server.expect(once(), requestTo(
                        "http://outpatient-service:8107/api/internal/outpatient/registration-paid-events"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-17"))
                .andExpect(header("Idempotency-Key", "registration-paid-event-1"))
                .andExpect(request -> assertServiceToken(request.getHeaders()))
                .andExpect(jsonPath("$.eventId").value("registration-paid-event-1"))
                .andExpect(jsonPath("$.registrationId").value(11))
                .andExpect(jsonPath("$.patientId").value(501))
                .andExpect(jsonPath("$.departmentId").value(12))
                .andExpect(jsonPath("$.departmentName").value("全科门诊"))
                .andExpect(jsonPath("$.doctorProfileId").value(21))
                .andExpect(jsonPath("$.doctorStaffId").value(301))
                .andExpect(jsonPath("$.doctorName").value("医生A"))
                .andExpect(jsonPath("$.appointmentDate").value("2026-06-17"))
                .andExpect(jsonPath("$.chargeBillId").value(701))
                .andExpect(jsonPath("$.paymentRecordId").value(801))
                .andExpect(jsonPath("$.queueTicketId").value(901))
                .andExpect(jsonPath("$.sourcePaymentEventId").value("payment-event-1"))
                .andExpect(jsonPath("$.traceId").value("trace-17"))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\"}", MediaType.APPLICATION_JSON));

        client.applyRegistrationPaid(new ApplyOutpatientRegistrationPaidCommand(
                "registration-paid-event-1", 11L, 501L, 12L, "全科门诊", 21L, 301L,
                "医生A", LocalDate.of(2026, 6, 17), 701L, 801L, 901L, "payment-event-1", "trace-17"));

        server.verify();
    }

    private void assertServiceToken(HttpHeaders headers) throws IOException {
        String auth = headers.getFirst(SecurityConstants.AUTHORIZATION_HEADER);
        assertThat(auth).startsWith(SecurityConstants.BEARER_PREFIX);
        Claims claims = provider.parseAndValidate(
                auth.substring(SecurityConstants.BEARER_PREFIX.length()), "outpatient-service").getPayload();
        assertThat(claims.getSubject()).isEqualTo("registration-service");
        assertThat(claims.get("scope", String.class)).isEqualTo("outpatient.visit.apply-registration-paid");
        assertThat(claims.get("traceId", String.class)).isEqualTo("trace-17");
    }

    private ServiceTokenProperties properties() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        return properties;
    }

    private RestClient.Builder restClientBuilder(String baseUrl) {
        ObjectMapper objectMapper = new JacksonConfig().objectMapper();
        return RestClient.builder()
                .baseUrl(baseUrl)
                .messageConverters(converters -> {
                    converters.removeIf(MappingJackson2HttpMessageConverter.class::isInstance);
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                });
    }
}
