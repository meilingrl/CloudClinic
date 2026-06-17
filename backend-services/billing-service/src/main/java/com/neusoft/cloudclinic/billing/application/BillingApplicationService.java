package com.neusoft.cloudclinic.billing.application;

import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBill;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.domain.ChargeItem;
import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import com.neusoft.cloudclinic.billing.domain.PaymentStatus;
import com.neusoft.cloudclinic.billing.dto.ChargeBillResponse;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.CreateChargeBillResult;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PaymentResponse;
import com.neusoft.cloudclinic.billing.repository.ChargeBillRepository;
import com.neusoft.cloudclinic.billing.repository.ChargeItemRepository;
import com.neusoft.cloudclinic.billing.repository.PaymentRecordRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class BillingApplicationService {

    private final ChargeBillRepository chargeBillRepository;
    private final ChargeItemRepository chargeItemRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final BillingOutboxEventPublisher outboxEventPublisher;

    public BillingApplicationService(ChargeBillRepository chargeBillRepository,
            ChargeItemRepository chargeItemRepository, PaymentRecordRepository paymentRecordRepository,
            BillingOutboxEventPublisher outboxEventPublisher) {
        this.chargeBillRepository = chargeBillRepository;
        this.chargeItemRepository = chargeItemRepository;
        this.paymentRecordRepository = paymentRecordRepository;
        this.outboxEventPublisher = outboxEventPublisher;
    }

    @Transactional
    public CreateChargeBillResult createChargeBill(CreateChargeBillRequest request, String sourceService) {
        BillingBusinessType businessType = parseBusinessType(request.businessType());
        return chargeBillRepository.findByBusinessTypeAndBusinessId(businessType, request.businessId())
                .map(existing -> new CreateChargeBillResult(existing.getId(), existing.getStatus().name(), false))
                .orElseGet(() -> createNewChargeBill(request, businessType, sourceService));
    }

    @Transactional
    public PaymentResponse pay(Long chargeBillId, PayChargeBillRequest request) {
        ChargeBill bill = chargeBillRepository.findById(chargeBillId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        if (bill.getStatus() == ChargeBillStatus.PAID) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT);
        }
        if (bill.getStatus() != ChargeBillStatus.UNPAID) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT);
        }
        PaymentRecord payment = new PaymentRecord();
        payment.setPaymentNo("PAY" + UUID.randomUUID().toString().replace("-", "").substring(0, 24));
        payment.setChargeBillId(bill.getId());
        payment.setAmount(bill.getTotalAmount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setOperatorSource(request.operatorSource());
        paymentRecordRepository.save(payment);

        bill.setStatus(ChargeBillStatus.PAID);
        bill.setPaidAmount(bill.getTotalAmount());
        bill.setPaidAt(payment.getPaidAt());
        publishPaymentSucceeded(bill, payment);
        return new PaymentResponse(payment.getId(), payment.getPaymentNo(), bill.getId(), payment.getAmount(),
                payment.getStatus().name(), payment.getPaidAt());
    }

    @Transactional(readOnly = true)
    public List<ChargeBillResponse> listByPatient(Long patientId) {
        return chargeBillRepository.findByPatientIdOrderByCreatedAtDesc(patientId).stream()
                .map(this::toChargeBillResponse).toList();
    }

    @Transactional(readOnly = true)
    public ChargeBillResponse get(Long chargeBillId) {
        return toChargeBillResponse(chargeBillRepository.findById(chargeBillId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND)));
    }

    private CreateChargeBillResult createNewChargeBill(CreateChargeBillRequest request,
            BillingBusinessType businessType, String sourceService) {
        ChargeBill bill = new ChargeBill();
        bill.setBillNo("BILL" + UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        bill.setBusinessType(businessType);
        bill.setBusinessId(request.businessId());
        bill.setPatientId(request.patientId());
        bill.setTotalAmount(request.amount());
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setRefundedAmount(BigDecimal.ZERO);
        bill.setStatus(ChargeBillStatus.UNPAID);
        bill.setSourceService(sourceService);
        chargeBillRepository.save(bill);

        ChargeItem item = new ChargeItem();
        item.setChargeBillId(bill.getId());
        item.setItemName(request.itemName());
        item.setUnitPrice(request.amount());
        item.setQuantity(BigDecimal.ONE);
        item.setAmount(request.amount());
        item.setBusinessSource(businessType.name());
        item.setRefundable(true);
        chargeItemRepository.save(item);

        publishChargeBillCreated(bill);
        return new CreateChargeBillResult(bill.getId(), bill.getStatus().name(), true);
    }

    private BillingBusinessType parseBusinessType(String businessType) {
        try {
            return BillingBusinessType.valueOf(businessType);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "unsupported billing business type");
        }
    }

    private void publishChargeBillCreated(ChargeBill bill) {
        outboxEventPublisher.publish("ChargeBillCreatedEvent", "ChargeBill", bill.getId(), bill.getVersion(),
                "billing.charge-bill.created.v1", bill.getBusinessType().name(), Map.of(
                        "chargeBillId", bill.getId(),
                        "businessType", bill.getBusinessType().name(),
                        "businessId", bill.getBusinessId(),
                        "patientId", bill.getPatientId(),
                        "amount", bill.getTotalAmount(),
                        "status", bill.getStatus().name()));
    }

    private void publishPaymentSucceeded(ChargeBill bill, PaymentRecord payment) {
        outboxEventPublisher.publish("PaymentSucceededEvent", "PaymentRecord", payment.getId(), payment.getVersion(),
                "billing.payment.succeeded.v1", bill.getBusinessType().name(), Map.of(
                        "paymentRecordId", payment.getId(),
                        "chargeBillId", bill.getId(),
                        "businessType", bill.getBusinessType().name(),
                        "businessId", bill.getBusinessId(),
                        "patientId", bill.getPatientId(),
                        "amount", payment.getAmount(),
                        "paymentNo", payment.getPaymentNo(),
                        "paidAt", payment.getPaidAt().toString()));
    }

    private ChargeBillResponse toChargeBillResponse(ChargeBill bill) {
        return new ChargeBillResponse(bill.getId(), bill.getBillNo(), bill.getBusinessType(), bill.getBusinessId(),
                bill.getPatientId(), bill.getTotalAmount(), bill.getPaidAmount(), bill.getStatus(), bill.getPaidAt(),
                bill.getVersion());
    }
}
