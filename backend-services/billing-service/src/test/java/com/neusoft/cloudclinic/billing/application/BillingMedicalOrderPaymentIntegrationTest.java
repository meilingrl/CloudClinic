package com.neusoft.cloudclinic.billing.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.billing.BillingServiceApplication;
import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.ChargeItemRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = BillingServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:billing-medical-order-payment-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class BillingMedicalOrderPaymentIntegrationTest {

    @Autowired
    private BillingApplicationService service;
    @Autowired
    private ChargeBillRepository chargeBillRepository;
    @Autowired
    private ChargeItemRepository chargeItemRepository;
    @Autowired
    private PaymentRecordRepository paymentRecordRepository;
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        idempotencyRecordRepository.deleteAll();
        outboxEventRepository.deleteAll();
        paymentRecordRepository.deleteAll();
        chargeItemRepository.deleteAll();
        chargeBillRepository.deleteAll();
    }

    @Test
    void paymentSucceededEventCarriesMedicalOrderSnapshotForDownstreamTasks() throws Exception {
        var bill = service.createChargeBill(new CreateChargeBillRequest("EXAMINATION", 90001L, 1001L,
                new BigDecimal("68.00"), "胸部CT", 90001L, 80001L, 70001L, 6001L, 301L, 201L,
                21L, "放射科", "order:90001"), "outpatient-service");

        var payment = service.pay(bill.chargeBillId(), new PayChargeBillRequest("MOCK_PAY", "patient",
                "trace-order-pay"), "pay-order-90001");

        var persistedBill = chargeBillRepository.findById(bill.chargeBillId()).orElseThrow();
        assertThat(persistedBill.getBusinessType()).isEqualTo(BillingBusinessType.EXAMINATION);
        assertThat(persistedBill.getMedicalOrderId()).isEqualTo(90001L);
        assertThat(persistedBill.getVisitCaseId()).isEqualTo(80001L);
        assertThat(persistedBill.getDoctorProfileId()).isEqualTo(201L);

        var paymentEvent = outboxEventRepository.findAll().stream()
                .filter(event -> "PaymentSucceededEvent".equals(event.getEventType()))
                .findFirst().orElseThrow();
        JsonNode payload = objectMapper.readTree(paymentEvent.getPayloadJson()).path("payload");
        assertThat(payload.path("paymentRecordId").asLong()).isEqualTo(payment.paymentRecordId());
        assertThat(payload.path("businessType").asText()).isEqualTo("EXAMINATION");
        assertThat(payload.path("medicalOrderId").asLong()).isEqualTo(90001L);
        assertThat(payload.path("visitCaseId").asLong()).isEqualTo(80001L);
        assertThat(payload.path("registrationId").asLong()).isEqualTo(70001L);
        assertThat(payload.path("itemName").asText()).isEqualTo("胸部CT");
        assertThat(payload.path("departmentName").asText()).isEqualTo("放射科");
        assertThat(payload.path("amount").decimalValue()).isEqualByComparingTo("68.00");
        assertThat(payload.path("paidAt").asText()).isNotBlank();
    }
}
