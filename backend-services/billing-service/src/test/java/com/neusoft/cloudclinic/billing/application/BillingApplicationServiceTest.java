package com.neusoft.cloudclinic.billing.application;

import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBill;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.domain.ChargeItem;
import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.ChargeItemRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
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
    private final BillingOutboxEventPublisher outboxEventPublisher = mock(BillingOutboxEventPublisher.class);
    private final BillingApplicationService service = new BillingApplicationService(chargeBillRepository,
            chargeItemRepository, paymentRecordRepository, outboxEventPublisher);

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
}
