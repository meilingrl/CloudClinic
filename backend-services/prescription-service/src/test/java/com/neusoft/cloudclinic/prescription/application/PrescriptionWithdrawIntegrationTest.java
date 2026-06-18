package com.neusoft.cloudclinic.prescription.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.domain.OutboxEvent;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.prescription.PrescriptionServiceApplication;
import com.neusoft.cloudclinic.prescription.domain.Prescription;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionItem;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentReadModel;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentStatus;
import com.neusoft.cloudclinic.prescription.domain.PrescriptionStatus;
import com.neusoft.cloudclinic.prescription.dto.CancelChargeBillResult;
import com.neusoft.cloudclinic.prescription.dto.WithdrawPrescriptionRequest;
import com.neusoft.cloudclinic.prescription.infrastructure.billing.BillingServiceClient;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionItemRepository;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionPaymentReadModelRepository;
import com.neusoft.cloudclinic.prescription.repository.PrescriptionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@SpringBootTest(classes = {
        PrescriptionServiceApplication.class,
        PrescriptionWithdrawIntegrationTest.TestClients.class
}, properties = {
        "spring.datasource.url=jdbc:h2:mem:prescription-withdraw-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PrescriptionWithdrawIntegrationTest {

    @Autowired
    private PrescriptionApplicationService service;
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private PrescriptionItemRepository itemRepository;
    @Autowired
    private PrescriptionPaymentReadModelRepository paymentReadModelRepository;
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;
    @Autowired
    private TestBillingClient billingClient;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        idempotencyRecordRepository.deleteAll();
        outboxEventRepository.deleteAll();
        paymentReadModelRepository.deleteAll();
        itemRepository.deleteAll();
        prescriptionRepository.deleteAll();
        billingClient.reset();
    }

    @Test
    void withdrawReplaysSameIdempotencyKeyAndRejectsConflictingBody() {
        Prescription prescription = prescription(71001L);
        item(prescription.getId());
        payment(prescription.getId(), 71001L);

        var first = service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("患者暂不取药"), "rx-withdraw-key-1", "trace-withdraw");
        var replay = service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("患者暂不取药"), "rx-withdraw-key-1", "trace-withdraw");

        assertThat(replay.id()).isEqualTo(first.id());
        assertThat(replay.status()).isEqualTo(PrescriptionStatus.WITHDRAWN);
        assertThat(replay.withdrawReason()).isEqualTo("患者暂不取药");
        assertThat(billingClient.cancelCalls).isEqualTo(1);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
        assertThat(idempotencyRecordRepository.findByIdempotencyKey("rx-withdraw-key-1")).isPresent();

        assertThatThrownBy(() -> service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("换一个原因"), "rx-withdraw-key-1", "trace-withdraw"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.IDEMPOTENCY_REPLAY));
    }

    @Test
    void withdrawSuccessPersistsStateAndPrescriptionWithdrawnOutbox() throws Exception {
        Prescription prescription = prescription(71002L);
        item(prescription.getId());
        payment(prescription.getId(), 71002L);

        service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("重复开方撤回"), "rx-withdraw-key-2", "trace-withdraw-2");

        Prescription withdrawn = prescriptionRepository.findById(prescription.getId()).orElseThrow();
        assertThat(withdrawn.getStatus()).isEqualTo(PrescriptionStatus.WITHDRAWN);
        assertThat(withdrawn.getWithdrawReason()).isEqualTo("重复开方撤回");
        assertThat(withdrawn.getCompensationStatus()).isNull();
        assertThat(outboxEventRepository.findAll()).extracting(OutboxEvent::getEventType)
                .containsExactly("PrescriptionWithdrawnEvent");
        var payload = objectMapper.readTree(outboxEventRepository.findAll().get(0).getPayloadJson()).path("payload");
        assertThat(payload.path("prescriptionId").asLong()).isEqualTo(prescription.getId());
        assertThat(payload.path("patientId").asLong()).isEqualTo(1001L);
        assertThat(payload.path("visitCaseId").asLong()).isEqualTo(80023L);
        assertThat(payload.path("doctorStaffId").asLong()).isEqualTo(301L);
        assertThat(payload.path("chargeBillId").asLong()).isEqualTo(71002L);
        assertThat(payload.path("withdrawReason").asText()).isEqualTo("重复开方撤回");
        assertThat(payload.path("sourceCommandId").asText()).isEqualTo("rx-withdraw-key-2");
        assertThat(payload.path("traceId").asText()).isEqualTo("trace-withdraw-2");
    }

    @Test
    void billingCancelFailureKeepsPrescriptionConfirmedAndRetryCompletesWithdraw() {
        billingClient.failCancel = true;
        Prescription prescription = prescription(71003L);
        item(prescription.getId());
        payment(prescription.getId(), 71003L);

        service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("先失败后重试"), "rx-withdraw-key-3", "trace-withdraw-3");

        Prescription pending = prescriptionRepository.findById(prescription.getId()).orElseThrow();
        assertThat(pending.getStatus()).isEqualTo(PrescriptionStatus.CONFIRMED);
        assertThat(pending.getCompensationStatus()).isEqualTo("PENDING");
        assertThat(pending.getCompensationAction()).isEqualTo("CANCEL_UNPAID_CHARGE_BILL");
        assertThat(outboxEventRepository.findAll()).isEmpty();

        billingClient.failCancel = false;
        service.retryWithdrawCompensation(prescription.getId());

        Prescription withdrawn = prescriptionRepository.findById(prescription.getId()).orElseThrow();
        assertThat(withdrawn.getStatus()).isEqualTo(PrescriptionStatus.WITHDRAWN);
        assertThat(withdrawn.getCompensationStatus()).isNull();
        assertThat(outboxEventRepository.findAll()).extracting(OutboxEvent::getEventType)
                .containsExactly("PrescriptionWithdrawnEvent");
    }

    @Test
    void withdrawWithoutChargeBillRecordsCompensationAndDoesNotPublish() {
        Prescription prescription = prescription(null);
        item(prescription.getId());
        payment(prescription.getId(), null);

        service.withdraw(doctorUser(), prescription.getId(),
                new WithdrawPrescriptionRequest("账单未就绪"), "rx-withdraw-key-4", "trace-withdraw-4");

        Prescription pending = prescriptionRepository.findById(prescription.getId()).orElseThrow();
        assertThat(pending.getStatus()).isEqualTo(PrescriptionStatus.CONFIRMED);
        assertThat(pending.getCompensationAction()).isEqualTo("WAIT_CHARGE_BILL_BEFORE_WITHDRAW");
        assertThat(pending.getCompensationContext()).contains("rx-withdraw-key-4");
        assertThat(outboxEventRepository.findAll()).isEmpty();
    }

    private Prescription prescription(Long chargeBillId) {
        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo("RXW" + System.nanoTime());
        prescription.setStatus(PrescriptionStatus.CONFIRMED);
        prescription.setMedicalOrderId(90023L);
        prescription.setVisitCaseId(80023L);
        prescription.setRegistrationId(70023L);
        prescription.setPatientId(1001L);
        prescription.setDoctorStaffId(301L);
        prescription.setDepartmentId(21L);
        prescription.setDiagnosisSummary("上呼吸道感染");
        prescription.setTotalAmount(new BigDecimal("28.00"));
        prescription.setChargeBillId(chargeBillId);
        prescription.setConfirmedAt(LocalDateTime.of(2026, 6, 18, 9, 0));
        return prescriptionRepository.saveAndFlush(prescription);
    }

    private PrescriptionItem item(Long prescriptionId) {
        PrescriptionItem item = new PrescriptionItem();
        item.setPrescriptionId(prescriptionId);
        item.setDrugId(60023L);
        item.setDrugName("阿莫西林胶囊");
        item.setDosage("0.5g");
        item.setUsageMethod("口服");
        item.setFrequency("每日三次");
        item.setDurationDays(3);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("14.00"));
        item.setAmount(new BigDecimal("28.00"));
        return itemRepository.saveAndFlush(item);
    }

    private PrescriptionPaymentReadModel payment(Long prescriptionId, Long chargeBillId) {
        PrescriptionPaymentReadModel payment = new PrescriptionPaymentReadModel();
        payment.setPrescriptionId(prescriptionId);
        payment.setChargeBillId(chargeBillId);
        payment.setPaymentStatus(PrescriptionPaymentStatus.UNPAID);
        return paymentReadModelRepository.saveAndFlush(payment);
    }

    private CurrentUserInfo doctorUser() {
        return new CurrentUserInfo(2L, "DOCTOR", Set.of("DOCTOR"), null,
                301L, 21L, 31L, "default", 1L, 1L);
    }

    @TestConfiguration
    static class TestClients {
        @Bean
        @Primary
        BillingServiceClient billingServiceClient() {
            return new TestBillingClient();
        }
    }

    static class TestBillingClient extends BillingServiceClient {
        int cancelCalls;
        boolean failCancel;

        TestBillingClient() {
            super(null, null, null);
        }

        void reset() {
            cancelCalls = 0;
            failCancel = false;
        }

        @Override
        public CancelChargeBillResult cancelUnpaidChargeBill(Long chargeBillId, String reason, String traceId,
                String idempotencyKey) {
            cancelCalls++;
            if (failCancel) {
                return new CancelChargeBillResult(chargeBillId, "UNKNOWN", false);
            }
            return new CancelChargeBillResult(chargeBillId, "CANCELLED", true);
        }
    }
}
