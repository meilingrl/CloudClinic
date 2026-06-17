package com.neusoft.cloudclinic.billing.application;

import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBill;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.domain.ChargeItem;
import com.neusoft.cloudclinic.billing.domain.InvoiceRecord;
import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import com.neusoft.cloudclinic.billing.domain.RefundRecord;
import com.neusoft.cloudclinic.billing.domain.RefundStatus;
import com.neusoft.cloudclinic.billing.domain.SettlementRecord;
import com.neusoft.cloudclinic.billing.dto.ApplyRefundRequest;
import com.neusoft.cloudclinic.billing.dto.ApproveRefundRequest;
import com.neusoft.cloudclinic.billing.dto.CloseRefundRequest;
import com.neusoft.cloudclinic.billing.dto.CreateSettlementRequest;
import com.neusoft.cloudclinic.billing.dto.IssueInvoiceRequest;
import com.neusoft.cloudclinic.billing.dto.RejectRefundRequest;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.ChargeItemRepository;
import com.neusoft.cloudclinic.billing.repository.InvoiceRecordRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.billing.repository.RefundRecordRepository;
import com.neusoft.cloudclinic.billing.repository.SettlementRecordRepository;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BillingApplicationServiceTest {

    private final ChargeBillRepository chargeBillRepository = mock(ChargeBillRepository.class);
    private final ChargeItemRepository chargeItemRepository = mock(ChargeItemRepository.class);
    private final PaymentRecordRepository paymentRecordRepository = mock(PaymentRecordRepository.class);
    private final RefundRecordRepository refundRecordRepository = mock(RefundRecordRepository.class);
    private final InvoiceRecordRepository invoiceRecordRepository = mock(InvoiceRecordRepository.class);
    private final SettlementRecordRepository settlementRecordRepository = mock(SettlementRecordRepository.class);
    private final BillingOutboxEventPublisher outboxEventPublisher = mock(BillingOutboxEventPublisher.class);
    private final BillingApplicationService service = new BillingApplicationService(chargeBillRepository,
            chargeItemRepository, paymentRecordRepository, refundRecordRepository, invoiceRecordRepository,
            settlementRecordRepository, outboxEventPublisher);

    @Test
    void createChargeBillCreatesBillItemAndOutboxEvent() {
        when(chargeBillRepository.findByBusinessTypeAndBusinessId(BillingBusinessType.REGISTRATION, 10L))
                .thenReturn(Optional.empty());
        when(chargeBillRepository.save(any(ChargeBill.class))).thenAnswer(invocation -> {
            ChargeBill bill = invocation.getArgument(0);
            ReflectionTestUtils.setField(bill, "id", 99L);
            return bill;
        });
        when(chargeItemRepository.save(any(ChargeItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.createChargeBill(request(), "registration-service");

        assertThat(result.chargeBillId()).isEqualTo(99L);
        assertThat(result.status()).isEqualTo("UNPAID");
        assertThat(result.created()).isTrue();
        verify(chargeItemRepository).save(any(ChargeItem.class));
        verify(outboxEventPublisher).publish(eq("ChargeBillCreatedEvent"), eq("ChargeBill"), eq(99L),
                any(), eq("billing.charge-bill.created.v1"), eq("REGISTRATION"), any());
    }

    @Test
    void createChargeBillIsIdempotentByBusinessKey() {
        ChargeBill existing = unpaidBill();
        ReflectionTestUtils.setField(existing, "id", 99L);
        when(chargeBillRepository.findByBusinessTypeAndBusinessId(BillingBusinessType.REGISTRATION, 10L))
                .thenReturn(Optional.of(existing));

        var result = service.createChargeBill(request(), "registration-service");

        assertThat(result.chargeBillId()).isEqualTo(99L);
        assertThat(result.created()).isFalse();
    }

    @Test
    void payMarksBillPaidCreatesPaymentAndPublishesPaymentSucceeded() {
        ChargeBill bill = unpaidBill();
        ReflectionTestUtils.setField(bill, "id", 99L);
        when(chargeBillRepository.findById(99L)).thenReturn(Optional.of(bill));
        when(paymentRecordRepository.save(any(PaymentRecord.class))).thenAnswer(invocation -> {
            PaymentRecord payment = invocation.getArgument(0);
            ReflectionTestUtils.setField(payment, "id", 100L);
            return payment;
        });

        var response = service.pay(99L, new PayChargeBillRequest("MOCK_PAY", "patient", "trace"));

        assertThat(response.paymentRecordId()).isEqualTo(100L);
        assertThat(bill.getStatus()).isEqualTo(ChargeBillStatus.PAID);
        assertThat(bill.getPaidAmount()).isEqualByComparingTo("20.00");
        verify(outboxEventPublisher).publish(eq("PaymentSucceededEvent"), eq("PaymentRecord"), eq(100L),
                any(), eq("billing.payment.succeeded.v1"), eq("REGISTRATION"), any());
    }

    @Test
    void payRejectsAlreadyPaidBill() {
        ChargeBill bill = unpaidBill();
        bill.setStatus(ChargeBillStatus.PAID);
        ReflectionTestUtils.setField(bill, "id", 99L);
        when(chargeBillRepository.findById(99L)).thenReturn(Optional.of(bill));

        assertThatThrownBy(() -> service.pay(99L, new PayChargeBillRequest("MOCK_PAY", "patient", "trace")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void refundCanSucceedRejectOrManuallyCloseAndPublishesEvents() {
        ChargeBill bill = paidBill();
        ReflectionTestUtils.setField(bill, "id", 99L);
        PaymentRecord payment = payment(100L, 99L, "20.00");
        when(chargeBillRepository.findById(99L)).thenReturn(Optional.of(bill));
        when(paymentRecordRepository.findFirstByChargeBillIdOrderByPaidAtDesc(99L)).thenReturn(Optional.of(payment));
        when(refundRecordRepository.findFirstByChargeBillIdAndStatusIn(eq(99L), any())).thenReturn(Optional.empty());
        when(refundRecordRepository.save(any(RefundRecord.class))).thenAnswer(invocation -> {
            RefundRecord refund = invocation.getArgument(0);
            ReflectionTestUtils.setField(refund, "id", 201L);
            ReflectionTestUtils.setField(refund, "version", 0L);
            return refund;
        });

        var applied = service.applyRefund(99L, new ApplyRefundRequest(new BigDecimal("20.00"), "退费", "cashier"));
        assertThat(applied.status()).isEqualTo(RefundStatus.APPLIED);
        verify(outboxEventPublisher).publish(eq("RefundAppliedEvent"), eq("RefundRecord"), eq(201L),
                eq(0L), eq("billing.refund.applied.v1"), eq("REGISTRATION"), any());

        RefundRecord refund = refund(201L, 99L, RefundStatus.APPLIED, "20.00");
        when(refundRecordRepository.findById(201L)).thenReturn(Optional.of(refund));
        var succeeded = service.approveRefund(201L, new ApproveRefundRequest("cashier", "ok", false));
        assertThat(succeeded.status()).isEqualTo(RefundStatus.SUCCEEDED);
        assertThat(bill.getStatus()).isEqualTo(ChargeBillStatus.REFUNDED);
        verify(outboxEventPublisher).publish(eq("RefundSucceededEvent"), eq("RefundRecord"), eq(201L),
                eq(0L), eq("billing.refund.succeeded.v1"), eq("REGISTRATION"), any());

        RefundRecord rejected = refund(202L, 99L, RefundStatus.APPLIED, "1.00");
        ReflectionTestUtils.setField(rejected, "version", 0L);
        when(refundRecordRepository.findById(202L)).thenReturn(Optional.of(rejected));
        assertThat(service.rejectRefund(202L, new RejectRefundRequest("资料不符", "cashier")).status())
                .isEqualTo(RefundStatus.REJECTED);
        verify(outboxEventPublisher).publish(eq("RefundRejectedEvent"), eq("RefundRecord"), eq(202L),
                eq(0L), eq("billing.refund.rejected.v1"), eq("REGISTRATION"), any());

        RefundRecord failed = refund(203L, 99L, RefundStatus.FAILED, "1.00");
        ReflectionTestUtils.setField(failed, "version", 0L);
        when(refundRecordRepository.findById(203L)).thenReturn(Optional.of(failed));
        assertThat(service.closeFailedRefund(203L, new CloseRefundRequest("线下处理", "cashier", true)).status())
                .isEqualTo(RefundStatus.MANUAL_CLOSED);
        verify(outboxEventPublisher).publish(eq("RefundManuallyClosedEvent"), eq("RefundRecord"), eq(203L),
                eq(0L), eq("billing.refund.manually-closed.v1"), eq("REGISTRATION"), any());
    }

    @Test
    void invoiceAndSettlementFlow() {
        ChargeBill bill = paidBill();
        ReflectionTestUtils.setField(bill, "id", 99L);
        when(chargeBillRepository.findById(99L)).thenReturn(Optional.of(bill));
        when(invoiceRecordRepository.findFirstByChargeBillIdAndStatus(eq(99L), any())).thenReturn(Optional.empty());
        when(invoiceRecordRepository.save(any(InvoiceRecord.class))).thenAnswer(invocation -> {
            InvoiceRecord invoice = invocation.getArgument(0);
            ReflectionTestUtils.setField(invoice, "id", 301L);
            return invoice;
        });

        var invoice = service.issueInvoice(99L, new IssueInvoiceRequest("cashier"));
        assertThat(invoice.chargeBillId()).isEqualTo(99L);
        assertThat(invoice.printedCount()).isEqualTo(1);

        LocalDate date = LocalDate.of(2026, 6, 17);
        when(settlementRecordRepository.findBySettlementDate(date)).thenReturn(Optional.empty());
        when(paymentRecordRepository.findByPaidAtBetween(any(), any()))
                .thenReturn(List.of(payment(100L, 99L, "20.00")));
        when(refundRecordRepository.findByStatusAndProcessedAtBetween(eq(RefundStatus.SUCCEEDED), any(), any()))
                .thenReturn(List.of(refund(201L, 99L, RefundStatus.SUCCEEDED, "5.00")));
        when(settlementRecordRepository.save(any(SettlementRecord.class))).thenAnswer(invocation -> {
            SettlementRecord settlement = invocation.getArgument(0);
            ReflectionTestUtils.setField(settlement, "id", 401L);
            ReflectionTestUtils.setField(settlement, "version", 0L);
            return settlement;
        });

        var settlement = service.createSettlement(new CreateSettlementRequest(date));
        assertThat(settlement.totalPaidAmount()).isEqualByComparingTo("20.00");
        assertThat(settlement.totalRefundedAmount()).isEqualByComparingTo("5.00");
        verify(outboxEventPublisher).publish(eq("SettlementGeneratedEvent"), eq("SettlementRecord"), eq(401L),
                eq(0L), eq("billing.settlement.generated.v1"), eq("SETTLEMENT"), any());
    }

    private CreateChargeBillRequest request() {
        return new CreateChargeBillRequest("REGISTRATION", 10L, 7L, BigDecimal.valueOf(20), "挂号费",
                "registration:10");
    }

    private ChargeBill unpaidBill() {
        ChargeBill bill = new ChargeBill();
        bill.setBillNo("BILLTEST");
        bill.setBusinessType(BillingBusinessType.REGISTRATION);
        bill.setBusinessId(10L);
        bill.setPatientId(7L);
        bill.setTotalAmount(BigDecimal.valueOf(20));
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setRefundedAmount(BigDecimal.ZERO);
        bill.setStatus(ChargeBillStatus.UNPAID);
        return bill;
    }

    private ChargeBill paidBill() {
        ChargeBill bill = unpaidBill();
        bill.setStatus(ChargeBillStatus.PAID);
        bill.setPaidAmount(new BigDecimal("20.00"));
        bill.setPaidAt(LocalDateTime.now());
        return bill;
    }

    private PaymentRecord payment(Long id, Long chargeBillId, String amount) {
        PaymentRecord payment = new PaymentRecord();
        ReflectionTestUtils.setField(payment, "id", id);
        payment.setPaymentNo("PAY" + id);
        payment.setChargeBillId(chargeBillId);
        payment.setAmount(new BigDecimal(amount));
        payment.setPaymentMethod("MOCK_PAY");
        payment.setPaidAt(LocalDateTime.now());
        return payment;
    }

    private RefundRecord refund(Long id, Long chargeBillId, RefundStatus status, String amount) {
        RefundRecord refund = new RefundRecord();
        ReflectionTestUtils.setField(refund, "id", id);
        ReflectionTestUtils.setField(refund, "version", 0L);
        refund.setRefundNo("RF" + id);
        refund.setChargeBillId(chargeBillId);
        refund.setPaymentRecordId(100L);
        refund.setBusinessType(BillingBusinessType.REGISTRATION);
        refund.setBusinessId(10L);
        refund.setPatientId(7L);
        refund.setAmount(new BigDecimal(amount));
        refund.setStatus(status);
        refund.setReason("退费");
        refund.setAppliedAt(LocalDateTime.now());
        return refund;
    }
}
