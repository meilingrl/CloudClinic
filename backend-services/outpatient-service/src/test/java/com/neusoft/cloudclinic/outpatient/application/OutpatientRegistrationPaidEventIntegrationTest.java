package com.neusoft.cloudclinic.outpatient.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.domain.OutboxStatus;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.outpatient.OutpatientServiceApplication;
import com.neusoft.cloudclinic.outpatient.dto.ApplyRegistrationPaidEventRequest;
import com.neusoft.cloudclinic.outpatient.repository.VisitCaseRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = OutpatientServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:outpatient-registration-integration-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class OutpatientRegistrationPaidEventIntegrationTest {

    @Autowired
    private OutpatientApplicationService service;

    @Autowired
    private VisitCaseRepository visitCaseRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        outboxEventRepository.deleteAll();
        visitCaseRepository.deleteAll();
    }

    @Test
    void appliesRegistrationPaidAndWritesVisitCaseCreatedEvent() throws Exception {
        var response = service.applyRegistrationPaid(request());

        assertThat(response.registrationId()).isEqualTo(11L);
        assertThat(visitCaseRepository.findByRegistrationId(11L)).isPresent();

        List<OutboxEvent> events = outboxEventRepository.findByStatus(OutboxStatus.NEW);
        assertThat(events).extracting(OutboxEvent::getEventType)
                .contains("VisitCaseCreatedEvent");
        OutboxEvent visitCaseCreated = events.stream()
                .filter(event -> "VisitCaseCreatedEvent".equals(event.getEventType()))
                .findFirst().orElseThrow();
        JsonNode envelope = objectMapper.readTree(visitCaseCreated.getPayloadJson());
        JsonNode payload = envelope.path("payload");
        assertThat(payload.path("visitCaseId").asLong()).isEqualTo(response.id());
        assertThat(payload.path("visitNo").asText()).isEqualTo(response.visitNo());
        assertThat(payload.path("registrationId").asLong()).isEqualTo(11L);
        assertThat(payload.path("patientId").asLong()).isEqualTo(501L);
        assertThat(payload.path("sourceEventId").asText()).isEqualTo("registration-paid-event-1");
        assertThat(payload.path("sourcePaymentEventId").asText()).isEqualTo("payment-event-1");
        assertThat(payload.path("queueTicketId").asLong()).isEqualTo(901L);
        assertThat(payload.path("paymentRecordId").asLong()).isEqualTo(801L);
        assertThat(payload.path("status").asText()).isEqualTo("WAITING");
    }

    @Test
    void duplicateRegistrationPaidDoesNotRepublishVisitCaseCreatedEvent() {
        service.applyRegistrationPaid(request());

        service.applyRegistrationPaid(request());

        assertThat(outboxEventRepository.findByStatus(OutboxStatus.NEW))
                .extracting(OutboxEvent::getEventType)
                .containsExactly("VisitCaseCreatedEvent");
    }

    private ApplyRegistrationPaidEventRequest request() {
        return new ApplyRegistrationPaidEventRequest("registration-paid-event-1", 11L, 501L, 12L,
                "全科门诊", 21L, 301L, "医生A", LocalDate.of(2026, 6, 17), 701L, 801L, 901L,
                "payment-event-1", "trace-17");
    }
}
