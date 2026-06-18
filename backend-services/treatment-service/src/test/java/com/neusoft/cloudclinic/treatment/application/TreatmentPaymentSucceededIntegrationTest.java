package com.neusoft.cloudclinic.treatment.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.treatment.TreatmentServiceApplication;
import com.neusoft.cloudclinic.treatment.domain.TreatmentTaskType;
import com.neusoft.cloudclinic.treatment.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.treatment.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.treatment.repository.TreatmentTaskRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = TreatmentServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:treatment-payment-loop-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class TreatmentPaymentSucceededIntegrationTest {

    @Autowired
    private TreatmentApplicationService service;
    @Autowired
    private TreatmentTaskRepository taskRepository;
    @Autowired
    private InboxEventRepository inboxEventRepository;
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        outboxEventRepository.deleteAll();
        inboxEventRepository.deleteAll();
        taskRepository.deleteAll();
    }

    @Test
    void refundSucceededCancelsOpenTaskWritesInboxAndPublishesRefundEvent() {
        var created = service.applyPaymentSucceeded(request("payment-event-tr-refund"));
        outboxEventRepository.deleteAll();

        var refunded = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-tr", "RefundSucceededEvent", 91011L, 71011L, 81011L,
                "TREATMENT", 90011L, 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-tr", "trace-refund-tr"));
        var duplicate = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-tr", "RefundSucceededEvent", 91011L, 71011L, 81011L,
                "TREATMENT", 90011L, 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-tr", "trace-refund-tr"));

        assertThat(duplicate.id()).isEqualTo(refunded.id()).isEqualTo(created.id());
        assertThat(taskRepository.findById(created.id()).orElseThrow().getStatus().name()).isEqualTo("CANCELLED");
        assertThat(inboxEventRepository.findByEventId("refund-event-tr")).isPresent();
        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("TreatmentRefundCompletedEvent");
    }

    @Test
    void paymentSucceededCreatesTreatmentTaskInboxAndTaskCreatedOutboxIdempotently() throws Exception {
        var created = service.applyPaymentSucceeded(request("payment-event-tr"));
        var duplicate = service.applyPaymentSucceeded(request("payment-event-tr"));

        assertThat(duplicate.id()).isEqualTo(created.id());
        assertThat(taskRepository.findAll()).hasSize(1);
        var task = taskRepository.findAll().get(0);
        assertThat(task.getTaskType()).isEqualTo(TreatmentTaskType.TREATMENT);
        assertThat(task.getMedicalOrderId()).isEqualTo(90011L);
        assertThat(task.getVisitCaseId()).isEqualTo(80011L);
        assertThat(inboxEventRepository.findByEventId("payment-event-tr")).isPresent();

        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("TreatmentTaskCreatedEvent");
        var payload = objectMapper.readTree(outboxEventRepository.findAll().get(0).getPayloadJson()).path("payload");
        assertThat(payload.path("taskId").asLong()).isEqualTo(created.id());
        assertThat(payload.path("medicalOrderId").asLong()).isEqualTo(90011L);
        assertThat(payload.path("chargeBillId").asLong()).isEqualTo(71011L);
        assertThat(payload.path("paymentRecordId").asLong()).isEqualTo(81011L);
        assertThat(payload.path("sourceEventId").asText()).isEqualTo("payment-event-tr");
    }

    private ApplyPaymentSucceededEventRequest request(String eventId) {
        return new ApplyPaymentSucceededEventRequest(eventId, 81011L, 71011L, "TREATMENT", 90011L,
                1001L, 90011L, 80011L, 70011L, 6011L, "雾化治疗", 301L, 201L, 21L, "治疗科",
                new BigDecimal("28.00"), LocalDateTime.of(2026, 6, 18, 10, 16, 30), "trace-tr");
    }
}
