package com.neusoft.cloudclinic.prescription.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.prescription.PrescriptionServiceApplication;
import com.neusoft.cloudclinic.prescription.domain.Prescription;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionItem;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentStatus;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionRefundStatus;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionStatus;
import com.neusoft.cloudclinic.prescription.dto.ApplyPaymentSucceededEventRequest;
import com.neusoft.cloudclinic.prescription.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionItemRepository;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionPaymentReadModelRepository;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = PrescriptionServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:prescription-payment-loop-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PrescriptionPaymentSucceededIntegrationTest {

    @Autowired
    private PrescriptionApplicationService service;
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private PrescriptionItemRepository itemRepository;
    @Autowired
    private PrescriptionPaymentReadModelRepository paymentReadModelRepository;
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
        paymentReadModelRepository.deleteAll();
        itemRepository.deleteAll();
        prescriptionRepository.deleteAll();
    }

    @Test
    void refundSucceededUpdatesPaymentReadModelInboxAndPublishesPrescriptionRefundEvent() {
        Prescription prescription = prescription();
        item(prescription.getId());
        service.applyPaymentSucceeded(new ApplyPaymentSucceededEventRequest("payment-event-rx-refund",
                81021L, 71021L, "PRESCRIPTION", prescription.getId(), 1001L, new BigDecimal("28.00"),
                LocalDateTime.of(2026, 6, 18, 10, 17, 30), "trace-rx"));
        outboxEventRepository.deleteAll();

        service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-rx", "RefundSucceededEvent", 91021L, 71021L, 81021L,
                "PRESCRIPTION", prescription.getId(), 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-rx", "trace-refund-rx"));
        service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-rx", "RefundSucceededEvent", 91021L, 71021L, 81021L,
                "PRESCRIPTION", prescription.getId(), 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-rx", "trace-refund-rx"));

        assertThat(paymentReadModelRepository.findByPrescriptionId(prescription.getId())).isPresent()
                .get().satisfies(payment -> {
                    assertThat(payment.getRefundRecordId()).isEqualTo(91021L);
                    assertThat(payment.getRefundStatus()).isEqualTo(PrescriptionRefundStatus.REFUNDED);
                    assertThat(payment.getRefundedAmount()).isEqualByComparingTo("28.00");
                });
        assertThat(inboxEventRepository.findByEventId("refund-event-rx")).isPresent();
        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("PrescriptionRefundCompletedEvent");
    }

    @Test
    void paymentSucceededMarksPrescriptionPaidWritesInboxAndPublishesPrescriptionPaid() throws Exception {
        Prescription prescription = prescription();
        PrescriptionItem item = item(prescription.getId());

        var response = service.applyPaymentSucceeded(new ApplyPaymentSucceededEventRequest("payment-event-rx",
                81021L, 71021L, "PRESCRIPTION", prescription.getId(), 1001L, new BigDecimal("28.00"),
                LocalDateTime.of(2026, 6, 18, 10, 17, 30), "trace-rx"));
        var duplicate = service.applyPaymentSucceeded(new ApplyPaymentSucceededEventRequest("payment-event-rx",
                81021L, 71021L, "PRESCRIPTION", prescription.getId(), 1001L, new BigDecimal("28.00"),
                LocalDateTime.of(2026, 6, 18, 10, 17, 30), "trace-rx"));

        assertThat(duplicate.id()).isEqualTo(response.id());
        assertThat(prescriptionRepository.findById(prescription.getId()).orElseThrow().getStatus())
                .isEqualTo(PrescriptionStatus.PAID);
        assertThat(paymentReadModelRepository.findByPrescriptionId(prescription.getId())).isPresent()
                .get().satisfies(payment -> {
                    assertThat(payment.getPaymentStatus()).isEqualTo(PrescriptionPaymentStatus.PAID);
                    assertThat(payment.getChargeBillId()).isEqualTo(71021L);
                    assertThat(payment.getPaymentRecordId()).isEqualTo(81021L);
                });
        assertThat(inboxEventRepository.findByEventId("payment-event-rx")).isPresent();

        assertThat(outboxEventRepository.findAll())
                .extracting(OutboxEvent::getEventType)
                .containsExactly("PrescriptionPaidEvent");
        var payload = objectMapper.readTree(outboxEventRepository.findAll().get(0).getPayloadJson()).path("payload");
        assertThat(payload.path("prescriptionId").asLong()).isEqualTo(prescription.getId());
        assertThat(payload.path("medicalOrderId").asLong()).isEqualTo(90021L);
        assertThat(payload.path("visitCaseId").asLong()).isEqualTo(80021L);
        assertThat(payload.path("chargeBillId").asLong()).isEqualTo(71021L);
        assertThat(payload.path("paymentRecordId").asLong()).isEqualTo(81021L);
        assertThat(payload.path("items").get(0).path("id").asLong()).isEqualTo(item.getId());
        assertThat(payload.path("items").get(0).path("drugName").asText()).isEqualTo("阿莫西林胶囊");
    }

    private Prescription prescription() {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo("RXTEST21");
        prescription.setStatus(PrescriptionStatus.CONFIRMED);
        prescription.setMedicalOrderId(90021L);
        prescription.setVisitCaseId(80021L);
        prescription.setRegistrationId(70021L);
        prescription.setPatientId(1001L);
        prescription.setDoctorStaffId(301L);
        prescription.setDepartmentId(21L);
        prescription.setDiagnosisSummary("上呼吸道感染");
        prescription.setTotalAmount(new BigDecimal("28.00"));
        prescription.setConfirmedAt(LocalDateTime.of(2026, 6, 18, 9, 0));
        return prescriptionRepository.saveAndFlush(prescription);
    }

    private PrescriptionItem item(Long prescriptionId) {
        PrescriptionItem item = new PrescriptionItem();
        item.setPrescriptionId(prescriptionId);
        item.setDrugId(60021L);
        item.setDrugName("阿莫西林胶囊");
        item.setDosage("0.5g");
        item.setUsageMethod("口服");
        item.setFrequency("每日三次");
        item.setDurationDays(3);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("14.00"));
        item.setAmount(new BigDecimal("28.00"));
        item.setRemarks("饭后服用");
        return itemRepository.saveAndFlush(item);
    }
}
