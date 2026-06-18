package com.neusoft.cloudclinic.pharmacy.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.pharmacy.PharmacyServiceApplication;
import com.neusoft.cloudclinic.pharmacy.domain.PharmacyReturnRecord;
import com.neusoft.cloudclinic.pharmacy.domain.PharmacyReturnStatus;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseStatus;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyPrescriptionPaidEventRequest;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyRefundTerminalEventRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseItemRequest;
import com.neusoft.cloudclinic.pharmacy.infrastructure.billing.BillingServiceClient;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseItemRepository;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseOrderRepository;
import com.neusoft.cloudclinic.pharmacy.repository.PharmacyReturnRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = PharmacyServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:pharmacy-prescription-paid-loop-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PharmacyPrescriptionPaidIntegrationTest {

    @Autowired
    private PharmacyApplicationService service;
    @Autowired
    private DispenseOrderRepository orderRepository;
    @Autowired
    private DispenseItemRepository itemRepository;
    @Autowired
    private PharmacyReturnRecordRepository returnRecordRepository;
    @Autowired
    private InboxEventRepository inboxEventRepository;
    @MockitoBean
    private BillingServiceClient billingServiceClient;

    @BeforeEach
    void clean() {
        inboxEventRepository.deleteAll();
        returnRecordRepository.deleteAll();
        itemRepository.deleteAll();
        orderRepository.deleteAll();
    }

    @Test
    void prescriptionPaidCreatesWaitingDispenseOrderAndInboxIdempotently() {
        var created = service.applyPrescriptionPaid(request("prescription-paid-event-1"));
        var duplicate = service.applyPrescriptionPaid(request("prescription-paid-event-1"));

        assertThat(duplicate.id()).isEqualTo(created.id());
        assertThat(orderRepository.findAll()).hasSize(1);
        var order = orderRepository.findAll().get(0);
        assertThat(order.getStatus()).isEqualTo(DispenseStatus.WAITING);
        assertThat(order.getPrescriptionId()).isEqualTo(101L);
        assertThat(order.getMedicalOrderId()).isEqualTo(90021L);
        assertThat(order.getChargeBillId()).isEqualTo(71021L);
        assertThat(order.getPaymentRecordId()).isEqualTo(81021L);
        assertThat(itemRepository.findByDispenseOrderIdOrderByIdAsc(order.getId()))
                .extracting("drugName")
                .containsExactly("阿莫西林胶囊");
        assertThat(inboxEventRepository.findByEventId("prescription-paid-event-1")).isPresent();
    }

    @Test
    void pharmacyReturnCompletesFromBillingRefundTerminalEventWithInbox() {
        var created = service.applyPrescriptionPaid(request("prescription-paid-event-return"));
        var order = orderRepository.findById(created.id()).orElseThrow();
        order.setStatus(DispenseStatus.DISPENSED);
        orderRepository.saveAndFlush(order);
        PharmacyReturnRecord record = new PharmacyReturnRecord();
        record.setReturnNo("PRTEST1");
        record.setDispenseOrderId(order.getId());
        record.setPrescriptionId(order.getPrescriptionId());
        record.setPatientId(order.getPatientId());
        record.setChargeBillId(order.getChargeBillId());
        record.setPaymentRecordId(order.getPaymentRecordId());
        record.setRefundRecordId(91031L);
        record.setReason("患者退药");
        record.setStatus(PharmacyReturnStatus.RETURN_REQUESTED);
        record.setRequestedAt(LocalDateTime.of(2026, 6, 18, 11, 0));
        returnRecordRepository.saveAndFlush(record);

        var response = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-pharmacy", "RefundSucceededEvent", 91031L, 71021L, 81021L,
                "PHARMACY_RETURN", record.getId(), 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-pharmacy", "trace-refund-pharmacy"));
        var duplicate = service.applyRefundTerminal(new ApplyRefundTerminalEventRequest(
                "refund-event-pharmacy", "RefundSucceededEvent", 91031L, 71021L, 81021L,
                "PHARMACY_RETURN", record.getId(), 1001L, new BigDecimal("28.00"), "SUCCEEDED",
                "billing-service", "refund-event-pharmacy", "trace-refund-pharmacy"));

        assertThat(duplicate.id()).isEqualTo(response.id());
        assertThat(returnRecordRepository.findById(record.getId()).orElseThrow().getStatus())
                .isEqualTo(PharmacyReturnStatus.RETURNED);
        assertThat(orderRepository.findById(order.getId()).orElseThrow().getReturnStatus())
                .isEqualTo(PharmacyReturnStatus.RETURNED);
        assertThat(inboxEventRepository.findByEventId("refund-event-pharmacy")).isPresent();
    }

    private ApplyPrescriptionPaidEventRequest request(String eventId) {
        return new ApplyPrescriptionPaidEventRequest(eventId, 101L, "RX101", 90021L, 80021L, 70021L,
                1001L, 301L, 21L, 71021L, 81021L, new BigDecimal("28.00"),
                LocalDateTime.of(2026, 6, 18, 10, 17, 30),
                List.of(new DispenseItemRequest(60021L, "阿莫西林胶囊", "0.5g", "口服", "每日三次",
                        3, 2, new BigDecimal("14.00"), new BigDecimal("28.00"), "饭后服用")),
                "trace-pharmacy");
    }
}
