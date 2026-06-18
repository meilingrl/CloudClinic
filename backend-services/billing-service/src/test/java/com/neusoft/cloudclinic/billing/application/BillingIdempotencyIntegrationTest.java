package com.neusoft.cloudclinic.billing.application;

import com.neusoft.cloudclinic.billing.BillingServiceApplication;
import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBill;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = BillingServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:billing-idempotency-integration-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class BillingIdempotencyIntegrationTest {

    @Autowired
    private BillingApplicationService service;
    @Autowired
    private ChargeBillRepository chargeBillRepository;
    @Autowired
    private PaymentRecordRepository paymentRecordRepository;
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @BeforeEach
    void clean() {
        idempotencyRecordRepository.deleteAll();
        outboxEventRepository.deleteAll();
        paymentRecordRepository.deleteAll();
        chargeBillRepository.deleteAll();
    }

    @Test
    void payReplaysCompletedResponseWithoutSecondPaymentOrOutbox() {
        ChargeBill bill = unpaidBill(10L);

        var first = service.payForCurrentPatient(patientUser(), bill.getId(), request("MOCK_PAY"), "pay-key-1");
        var replay = service.payForCurrentPatient(patientUser(), bill.getId(), request("MOCK_PAY"), "pay-key-1");

        assertThat(replay.paymentRecordId()).isEqualTo(first.paymentRecordId());
        assertThat(replay.paymentNo()).isEqualTo(first.paymentNo());
        assertThat(replay.chargeBillId()).isEqualTo(first.chargeBillId());
        assertThat(replay.status()).isEqualTo(first.status());
        assertThat(paymentRecordRepository.findAll()).hasSize(1);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
        assertThat(idempotencyRecordRepository.findByIdempotencyKey("pay-key-1")).isPresent()
                .get().extracting(record -> record.getResponseSnapshot()).asString().contains("paymentRecordId");
    }

    @Test
    void paySameKeyDifferentRequestConflictsAndDoesNotMutateAgain() {
        ChargeBill bill = unpaidBill(11L);
        service.payForCurrentPatient(patientUser(), bill.getId(), request("MOCK_PAY"), "pay-key-2");

        assertThatThrownBy(() -> service.payForCurrentPatient(patientUser(), bill.getId(), request("WECHAT"),
                "pay-key-2"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.IDEMPOTENCY_REPLAY));

        assertThat(paymentRecordRepository.findAll()).hasSize(1);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
    }

    @Test
    void cancelUnpaidChargeBillPreservesPaidBillAndCancelsOnlyUnpaidBill() {
        ChargeBill unpaid = unpaidBill(12L);
        ChargeBill paid = unpaidBill(13L);
        paid.setStatus(ChargeBillStatus.PAID);
        paid.setPaidAmount(paid.getTotalAmount());
        chargeBillRepository.saveAndFlush(paid);

        var cancelled = service.cancelUnpaidChargeBill(unpaid.getId(), "patient cancelled");

        assertThat(cancelled.status()).isEqualTo("CANCELLED");
        assertThat(chargeBillRepository.findById(unpaid.getId()).orElseThrow().getStatus())
                .isEqualTo(ChargeBillStatus.CANCELLED);
        assertThatThrownBy(() -> service.cancelUnpaidChargeBill(paid.getId(), "paid cannot cancel"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STATE_CONFLICT));
        assertThat(chargeBillRepository.findById(paid.getId()).orElseThrow().getStatus())
                .isEqualTo(ChargeBillStatus.PAID);
    }

    private ChargeBill unpaidBill(long businessId) {
        ChargeBill bill = new ChargeBill();
        bill.setBillNo("BILLIDEMP" + businessId);
        bill.setBusinessType(BillingBusinessType.REGISTRATION);
        bill.setBusinessId(businessId);
        bill.setPatientId(7L);
        bill.setTotalAmount(new BigDecimal("20.00"));
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setRefundedAmount(BigDecimal.ZERO);
        bill.setStatus(ChargeBillStatus.UNPAID);
        return chargeBillRepository.saveAndFlush(bill);
    }

    private PayChargeBillRequest request(String method) {
        return new PayChargeBillRequest(method, "patient", "trace");
    }

    private CurrentUserInfo patientUser() {
        return new CurrentUserInfo(1L, "PATIENT", Set.of("PATIENT"), 7L, null,
                null, null, "default", 1L, 1L);
    }
}
