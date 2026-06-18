package com.neusoft.cloudclinic.billing.application;

import com.neusoft.cloudclinic.billing.BillingServiceApplication;
import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBill;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.domain.InvoiceRecord;
import com.neusoft.cloudclinic.billing.domain.InvoiceStatus;
import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import com.neusoft.cloudclinic.billing.domain.PaymentStatus;
import com.neusoft.cloudclinic.billing.domain.RefundRecord;
import com.neusoft.cloudclinic.billing.domain.RefundStatus;
import com.neusoft.cloudclinic.billing.domain.SettlementStatus;
import com.neusoft.cloudclinic.billing.dto.ConfirmSettlementAdjustmentRequest;
import com.neusoft.cloudclinic.billing.dto.CreateSettlementRequest;
import com.neusoft.cloudclinic.billing.dto.ExportSettlementRequest;
import com.neusoft.cloudclinic.billing.dto.IssueInvoiceRequest;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.InvoiceRecordRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.billing.repository.RefundRecordRepository;
import com.neusoft.cloudclinic.billing.repository.SettlementRecordRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = BillingServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:billing-invoice-audit-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.main.allow-bean-definition-overriding=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class BillingInvoiceAuditingIntegrationTest {

    @Autowired
    private BillingApplicationService billingApplicationService;

    @Autowired
    private ChargeBillRepository chargeBillRepository;

    @Autowired
    private InvoiceRecordRepository invoiceRecordRepository;

    @Autowired
    private PaymentRecordRepository paymentRecordRepository;

    @Autowired
    private RefundRecordRepository refundRecordRepository;

    @Autowired
    private SettlementRecordRepository settlementRecordRepository;

    @BeforeEach
    void setUp() {
        settlementRecordRepository.deleteAll();
        refundRecordRepository.deleteAll();
        paymentRecordRepository.deleteAll();
        invoiceRecordRepository.deleteAll();
        chargeBillRepository.deleteAll();
        CurrentUserHolder.clear();
    }

    @AfterEach
    void tearDown() {
        CurrentUserHolder.clear();
    }

    @Test
    void issueInvoiceForOperatorPersistsCreatedByAndUpdatedByFromCurrentUserHolder() {
        ChargeBill bill = persistPaidBill(10L);
        CurrentUserInfo operator = billingOperator(1001L, "CASHIER");
        CurrentUserHolder.set(operator);

        var response = billingApplicationService.issueInvoiceForOperator(operator, bill.getId(),
                new IssueInvoiceRequest("client"));

        InvoiceRecord invoice = invoiceRecordRepository.findById(response.id()).orElseThrow();
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.ISSUED);
        assertThat(invoice.getCreatedBy()).isEqualTo("1001");
        assertThat(invoice.getUpdatedBy()).isEqualTo("1001");
        assertThat(invoice.getCreatedBy()).isNotEqualTo("client");
        assertThat(invoice.getUpdatedBy()).isNotEqualTo("client");
    }

    @Test
    void reprintInvoiceForOperatorUpdatesUpdatedByAndKeepsCreatedBy() {
        ChargeBill bill = persistPaidBill(11L);
        CurrentUserInfo cashier = billingOperator(1001L, "CASHIER");
        CurrentUserHolder.set(cashier);
        var issued = billingApplicationService.issueInvoiceForOperator(cashier, bill.getId(),
                new IssueInvoiceRequest("client"));

        InvoiceRecord created = invoiceRecordRepository.findById(issued.id()).orElseThrow();
        assertThat(created.getCreatedBy()).isEqualTo("1001");
        assertThat(created.getUpdatedBy()).isEqualTo("1001");
        assertThat(created.getPrintedCount()).isEqualTo(1);

        CurrentUserInfo admin = billingOperator(1002L, "ADMIN");
        CurrentUserHolder.set(admin);
        var reprinted = billingApplicationService.reprintInvoiceForOperator(admin, issued.id());

        InvoiceRecord updated = invoiceRecordRepository.findById(reprinted.id()).orElseThrow();
        assertThat(updated.getCreatedBy()).isEqualTo("1001");
        assertThat(updated.getUpdatedBy()).isEqualTo("1002");
        assertThat(updated.getPrintedCount()).isEqualTo(2);
    }

    @Test
    void issueInvoiceForOperatorReturnsExistingInvoiceWithoutAuditingUpdate() {
        ChargeBill bill = persistPaidBill(12L);
        CurrentUserInfo cashier = billingOperator(1001L, "CASHIER");
        CurrentUserHolder.set(cashier);
        var firstResponse = billingApplicationService.issueInvoiceForOperator(cashier, bill.getId(),
                new IssueInvoiceRequest("client"));

        InvoiceRecord firstInvoice = invoiceRecordRepository.findById(firstResponse.id()).orElseThrow();
        Long invoiceId = firstInvoice.getId();
        String createdBy = firstInvoice.getCreatedBy();
        String updatedBy = firstInvoice.getUpdatedBy();
        Integer printedCount = firstInvoice.getPrintedCount();
        var lastPrintedAt = firstInvoice.getLastPrintedAt();

        CurrentUserInfo admin = billingOperator(1002L, "ADMIN");
        CurrentUserHolder.set(admin);
        var secondResponse = billingApplicationService.issueInvoiceForOperator(admin, bill.getId(),
                new IssueInvoiceRequest("admin-client"));

        assertThat(secondResponse.id()).isEqualTo(invoiceId);
        assertThat(invoiceRecordRepository.findByChargeBillIdOrderByCreatedAtDesc(bill.getId()))
                .hasSize(1)
                .extracting(InvoiceRecord::getId)
                .containsExactly(invoiceId);

        InvoiceRecord unchanged = invoiceRecordRepository.findById(invoiceId).orElseThrow();
        assertThat(unchanged.getCreatedBy()).isEqualTo(createdBy).isEqualTo("1001");
        assertThat(unchanged.getUpdatedBy()).isEqualTo(updatedBy).isEqualTo("1001");
        assertThat(unchanged.getPrintedCount()).isEqualTo(printedCount).isEqualTo(1);
        assertThat(unchanged.getLastPrintedAt()).isEqualTo(lastPrintedAt);
    }

    @Test
    void settlementGenerationPersistsInvoiceManualCloseAdjustmentAndExportAuditFacts() {
        LocalDate settlementDate = LocalDate.of(2026, 6, 18);
        LocalDateTime businessTime = settlementDate.atTime(10, 0);
        ChargeBill bill = persistPaidBill(13L);
        paymentRecordRepository.save(payment("PAYSETTLE1", bill.getId(), "20.00", businessTime));
        refundRecordRepository.save(refund("RFSETTLE1", bill, RefundStatus.SUCCEEDED, "5.00",
                businessTime.minusHours(1), businessTime.plusMinutes(10), null));
        refundRecordRepository.save(refund("RFSETTLE2", bill, RefundStatus.MANUAL_CLOSED, "3.00",
                businessTime.minusHours(1), null, businessTime.plusMinutes(20)));

        CurrentUserInfo cashier = billingOperator(1001L, "CASHIER");
        CurrentUserHolder.set(cashier);
        var invoice = billingApplicationService.issueInvoiceForOperator(cashier, bill.getId(),
                new IssueInvoiceRequest("client"));
        InvoiceRecord invoiceRecord = invoiceRecordRepository.findById(invoice.id()).orElseThrow();
        invoiceRecord.setIssuedAt(businessTime.plusMinutes(30));
        invoiceRecordRepository.saveAndFlush(invoiceRecord);

        var generated = billingApplicationService.createSettlementForOperator(cashier,
                new CreateSettlementRequest(settlementDate));

        assertThat(generated.totalPaidAmount()).isEqualByComparingTo("20.00");
        assertThat(generated.totalRefundedAmount()).isEqualByComparingTo("5.00");
        assertThat(generated.totalManualClosedRefundAmount()).isEqualByComparingTo("3.00");
        assertThat(generated.totalInvoiceAmount()).isEqualByComparingTo("20.00");
        assertThat(generated.paymentCount()).isEqualTo(1);
        assertThat(generated.refundCount()).isEqualTo(1);
        assertThat(generated.manualClosedRefundCount()).isEqualTo(1);
        assertThat(generated.invoiceCount()).isEqualTo(1);

        CurrentUserInfo admin = billingOperator(1002L, "ADMIN");
        CurrentUserHolder.set(admin);
        var adjusted = billingApplicationService.confirmSettlementAdjustmentForOperator(admin, generated.id(),
                new ConfirmSettlementAdjustmentRequest(new BigDecimal("1.25"), "cash diff", "client"));
        assertThat(adjusted.adjustmentAmount()).isEqualByComparingTo("1.25");
        assertThat(adjusted.adjustmentConfirmedBy()).isEqualTo("1002");

        var confirmed = billingApplicationService.confirmSettlementForOperator(admin, generated.id(), null);
        assertThat(confirmed.status()).isEqualTo(SettlementStatus.CONFIRMED);
        assertThat(confirmed.confirmedBy()).isEqualTo("1002");

        var exported = billingApplicationService.exportSettlementForOperator(admin, generated.id(),
                new ExportSettlementRequest("CSV", "client"));
        assertThat(exported.exportedBy()).isEqualTo("1002");
        assertThat(exported.exportFormat()).isEqualTo("CSV");
        assertThat(exported.exportCount()).isEqualTo(1);

        var persisted = settlementRecordRepository.findById(generated.id()).orElseThrow();
        assertThat(persisted.getTotalInvoiceAmount()).isEqualByComparingTo("20.00");
        assertThat(persisted.getTotalManualClosedRefundAmount()).isEqualByComparingTo("3.00");
        assertThat(persisted.getExportedBy()).isEqualTo("1002");
    }

    private CurrentUserInfo billingOperator(long accountId, String role) {
        return new CurrentUserInfo(accountId, role, Set.of(role), null, 10L, null, null, "default", 0L, 0L);
    }

    private ChargeBill persistPaidBill(long businessId) {
        ChargeBill bill = new ChargeBill();
        bill.setBillNo("BILL" + businessId);
        bill.setBusinessType(BillingBusinessType.REGISTRATION);
        bill.setBusinessId(businessId);
        bill.setPatientId(7L);
        bill.setTotalAmount(new BigDecimal("20.00"));
        bill.setPaidAmount(new BigDecimal("20.00"));
        bill.setRefundedAmount(BigDecimal.ZERO);
        bill.setStatus(ChargeBillStatus.PAID);
        return chargeBillRepository.save(bill);
    }

    private PaymentRecord payment(String paymentNo, Long chargeBillId, String amount, LocalDateTime paidAt) {
        PaymentRecord payment = new PaymentRecord();
        payment.setPaymentNo(paymentNo);
        payment.setChargeBillId(chargeBillId);
        payment.setAmount(new BigDecimal(amount));
        payment.setPaymentMethod("MOCK_PAY");
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setPaidAt(paidAt);
        payment.setOperatorSource("integration");
        return payment;
    }

    private RefundRecord refund(String refundNo, ChargeBill bill, RefundStatus status, String amount,
            LocalDateTime appliedAt, LocalDateTime processedAt, LocalDateTime closedAt) {
        RefundRecord refund = new RefundRecord();
        refund.setRefundNo(refundNo);
        refund.setChargeBillId(bill.getId());
        refund.setBusinessType(bill.getBusinessType());
        refund.setBusinessId(bill.getBusinessId());
        refund.setPatientId(bill.getPatientId());
        refund.setAmount(new BigDecimal(amount));
        refund.setStatus(status);
        refund.setReason("integration");
        refund.setAppliedAt(appliedAt);
        refund.setProcessedAt(processedAt);
        refund.setClosedAt(closedAt);
        return refund;
    }
}
