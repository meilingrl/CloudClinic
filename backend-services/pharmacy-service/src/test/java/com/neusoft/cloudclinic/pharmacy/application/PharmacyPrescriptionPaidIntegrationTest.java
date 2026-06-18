package com.neusoft.cloudclinic.pharmacy.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.repository.InboxEventRepository;
import com.neusoft.cloudclinic.pharmacy.PharmacyServiceApplication;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseStatus;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyPrescriptionPaidEventRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseItemRequest;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseItemRepository;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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
    private InboxEventRepository inboxEventRepository;

    @BeforeEach
    void clean() {
        inboxEventRepository.deleteAll();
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

    private ApplyPrescriptionPaidEventRequest request(String eventId) {
        return new ApplyPrescriptionPaidEventRequest(eventId, 101L, "RX101", 90021L, 80021L, 70021L,
                1001L, 301L, 21L, 71021L, 81021L, new BigDecimal("28.00"),
                LocalDateTime.of(2026, 6, 18, 10, 17, 30),
                List.of(new DispenseItemRequest(60021L, "阿莫西林胶囊", "0.5g", "口服", "每日三次",
                        3, 2, new BigDecimal("14.00"), new BigDecimal("28.00"), "饭后服用")),
                "trace-pharmacy");
    }
}
