package com.neusoft.cloudclinic.medicaltech.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.medicaltech.MedicalTechServiceApplication;
import com.neusoft.cloudclinic.medicaltech.domain.MedicalTechTaskType;
import com.neusoft.cloudclinic.medicaltech.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.medicaltech.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.medicaltech.repository.MedicalTechTaskRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = MedicalTechServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:medicaltech-payment-loop-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class MedicalTechPaymentSucceededIntegrationTest {

    @Autowired
    private MedicalTechApplicationService service;
    @Autowired
    private MedicalTechTaskRepository taskRepository;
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
        var created = service.applyPaymentSucceeded(request("payment-event-mt-refund"));
        outboxEventRepository.deleteAll();

        var refunded = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-mt", "RefundSucceededEvent", 91001L, 71001L, 81001L,
                "EXAMINATION", 90001L, 1001L, new BigDecimal("68.00"), "SUCCEEDED",
                "billing-service", "refund-event-mt", "trace-refund-mt"));
        var duplicate = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-mt", "RefundSucceededEvent", 91001L, 71001L, 81001L,
                "EXAMINATION", 90001L, 1001L, new BigDecimal("68.00"), "SUCCEEDED",
                "billing-service", "refund-event-mt", "trace-refund-mt"));

        assertThat(duplicate.id()).isEqualTo(refunded.id()).isEqualTo(created.id());
        assertThat(taskRepository.findById(created.id()).orElseThrow().getStatus().name()).isEqualTo("CANCELLED");
        assertThat(inboxEventRepository.findByEventId("refund-event-mt")).isPresent();
        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("MedicalTechRefundCompletedEvent");
    }

    @Test
    void paymentSucceededCreatesTaskInboxAndTaskCreatedOutboxIdempotently() throws Exception {
        var created = service.applyPaymentSucceeded(request("payment-event-mt"));
        var duplicate = service.applyPaymentSucceeded(request("payment-event-mt"));

        assertThat(duplicate.id()).isEqualTo(created.id());
        assertThat(taskRepository.findAll()).hasSize(1);
        var task = taskRepository.findAll().get(0);
        assertThat(task.getTaskType()).isEqualTo(MedicalTechTaskType.EXAMINATION);
        assertThat(task.getMedicalOrderId()).isEqualTo(90001L);
        assertThat(task.getVisitCaseId()).isEqualTo(80001L);
        assertThat(task.getChargeBillId()).isEqualTo(71001L);
        assertThat(inboxEventRepository.findByEventId("payment-event-mt")).isPresent();

        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("MedicalTechTaskCreatedEvent");
        var payload = objectMapper.readTree(outboxEventRepository.findAll().get(0).getPayloadJson()).path("payload");
        assertThat(payload.path("taskId").asLong()).isEqualTo(created.id());
        assertThat(payload.path("taskNo").asText()).isEqualTo(created.taskNo());
        assertThat(payload.path("medicalOrderId").asLong()).isEqualTo(90001L);
        assertThat(payload.path("chargeBillId").asLong()).isEqualTo(71001L);
        assertThat(payload.path("paymentRecordId").asLong()).isEqualTo(81001L);
        assertThat(payload.path("sourceEventId").asText()).isEqualTo("payment-event-mt");
    }

    private ApplyPaymentSucceededEventRequest request(String eventId) {
        return new ApplyPaymentSucceededEventRequest(eventId, 81001L, 71001L, "EXAMINATION", 90001L,
                1001L, 90001L, 80001L, 70001L, 6001L, "胸部CT", 301L, 201L, 21L, "放射科",
                new BigDecimal("68.00"), LocalDateTime.of(2026, 6, 18, 10, 15, 30), "trace-mt");
    }
}
