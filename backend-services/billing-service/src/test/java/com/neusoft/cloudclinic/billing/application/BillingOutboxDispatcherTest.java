package com.neusoft.cloudclinic.billing.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.billing.BillingServiceApplication;
import com.neusoft.cloudclinic.billing.infrastructure.registration.RegistrationServiceClient;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.domain.OutboxStatus;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.SecurityConstants;
import com.neusoft.cloudclinic.common.security.ServiceTokenProperties;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@SpringBootTest(classes = BillingServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:billing-outbox-dispatcher-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class BillingOutboxDispatcherTest {

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        outboxEventRepository.deleteAll();
    }

    @Test
    void dispatchesRegistrationPaymentSucceededEventFromRealOutboxRow() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://registration-service:8106");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BillingOutboxDispatcher dispatcher = new BillingOutboxDispatcher(outboxEventRepository, objectMapper,
                new RegistrationServiceClient(builder.build(), provider()));
        OutboxEvent event = outboxEventRepository.saveAndFlush(event("PaymentSucceededEvent", """
                {"eventId":"payment-event-1","eventType":"PaymentSucceededEvent","traceId":"trace-17","payload":{"businessType":"REGISTRATION","businessId":11,"chargeBillId":701,"paymentRecordId":801}}
                """));

        server.expect(once(), requestTo(
                        "http://registration-service:8106/api/internal/registration/payments/succeeded"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(SecurityConstants.X_TRACE_ID, "trace-17"))
                .andExpect(header("Idempotency-Key", "payment-event-1"))
                .andExpect(jsonPath("$.eventId").value("payment-event-1"))
                .andExpect(jsonPath("$.registrationId").value(11))
                .andExpect(jsonPath("$.chargeBillId").value(701))
                .andExpect(jsonPath("$.paymentRecordId").value(801))
                .andRespond(withSuccess("{\"code\":\"SUCCESS\"}", MediaType.APPLICATION_JSON));

        int published = dispatcher.dispatch(List.of(event));
        outboxEventRepository.saveAndFlush(event);

        assertThat(published).isEqualTo(1);
        assertThat(outboxEventRepository.findById(event.getId()).orElseThrow().getStatus())
                .isEqualTo(OutboxStatus.PUBLISHED);
        server.verify();
    }

    @Test
    void ignoresNonRegistrationPaymentEvents() {
        BillingOutboxDispatcher dispatcher = new BillingOutboxDispatcher(outboxEventRepository, objectMapper,
                new RegistrationServiceClient(RestClient.builder().baseUrl("http://127.0.0.1:9").build(), provider()));
        OutboxEvent event = outboxEventRepository.saveAndFlush(event("PaymentSucceededEvent", """
                {"eventId":"payment-event-2","eventType":"PaymentSucceededEvent","payload":{"businessType":"PRESCRIPTION","businessId":11,"chargeBillId":701,"paymentRecordId":801}}
                """));

        int published = dispatcher.dispatch(List.of(event));

        assertThat(published).isZero();
        assertThat(event.getStatus()).isEqualTo(OutboxStatus.NEW);
    }

    private OutboxEvent event(String eventType, String payloadJson) {
        OutboxEvent event = new OutboxEvent();
        event.setEventId(eventType + "-" + System.nanoTime());
        event.setEventType(eventType);
        event.setEventVersion(1);
        event.setTopic("cloudclinic.billing");
        event.setRoutingKey("billing.payment.succeeded.v1");
        event.setAggregateType("PaymentRecord");
        event.setAggregateId("801");
        event.setAggregateVersion(0);
        event.setPayloadJson(payloadJson);
        event.setStatus(OutboxStatus.NEW);
        event.setRetryCount(0);
        return event;
    }

    private ServiceTokenProvider provider() {
        ServiceTokenProperties properties = new ServiceTokenProperties();
        properties.setSecret("cloudclinic-service-token-secret-must-be-at-least-32-bytes");
        return new ServiceTokenProvider(properties);
    }
}
