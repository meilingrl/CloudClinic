package com.neusoft.cloudclinic.pharmacy.application;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseItem;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseOrder;
import com.neusoft.cloudclinic.pharmacy.domain.DispenseStatus;
import com.neusoft.cloudclinic.pharmacy.dto.ApplyPrescriptionPaidEventRequest;
import com.neusoft.cloudclinic.pharmacy.dto.CompleteDispenseRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseItemRequest;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseItemResponse;
import com.neusoft.cloudclinic.pharmacy.dto.DispenseOrderResponse;
import com.neusoft.cloudclinic.pharmacy.dto.PrepareDispenseRequest;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseItemRepository;
import com.neusoft.cloudclinic.pharmacy.repository.DispenseOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PharmacyApplicationService {

    private static final List<DispenseStatus> ACTIVE_QUEUE_STATUSES = List.of(
            DispenseStatus.WAITING, DispenseStatus.PREPARING, DispenseStatus.PREPARED);

    private final DispenseOrderRepository dispenseOrderRepository;
    private final DispenseItemRepository dispenseItemRepository;
    private final PharmacyOutboxEventPublisher outboxEventPublisher;

    public PharmacyApplicationService(DispenseOrderRepository dispenseOrderRepository,
            DispenseItemRepository dispenseItemRepository, PharmacyOutboxEventPublisher outboxEventPublisher) {
        this.dispenseOrderRepository = dispenseOrderRepository;
        this.dispenseItemRepository = dispenseItemRepository;
        this.outboxEventPublisher = outboxEventPublisher;
    }

    @Transactional
    public DispenseOrderResponse applyPrescriptionPaid(ApplyPrescriptionPaidEventRequest request) {
        return dispenseOrderRepository.findByPrescriptionId(request.prescriptionId())
                .map(existing -> toResponse(existing, items(existing.getId())))
                .orElseGet(() -> createWaitingOrder(request));
    }

    @Transactional(readOnly = true)
    public List<DispenseOrderResponse> queue(DispenseStatus status) {
        List<DispenseOrder> orders = status == null
                ? dispenseOrderRepository.findByStatusInOrderByCreatedAtAsc(ACTIVE_QUEUE_STATUSES)
                : dispenseOrderRepository.findByStatusOrderByCreatedAtAsc(status);
        return orders.stream().map(order -> toResponse(order, items(order.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public DispenseOrderResponse getOrder(Long orderId) {
        DispenseOrder order = requireOrder(orderId);
        return toResponse(order, items(order.getId()));
    }

    @Transactional(readOnly = true)
    public List<DispenseOrderResponse> listMine(CurrentUserInfo currentUser) {
        if (currentUser == null || currentUser.getPatientId() == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        return dispenseOrderRepository.findByPatientIdOrderByCreatedAtDesc(currentUser.getPatientId()).stream()
                .map(order -> toResponse(order, items(order.getId())))
                .toList();
    }

    @Transactional
    public DispenseOrderResponse prepare(Long orderId, CurrentUserInfo currentUser, PrepareDispenseRequest request) {
        DispenseOrder order = requireOrder(orderId);
        if (order.getStatus() == DispenseStatus.WAITING) {
            order.setStatus(DispenseStatus.PREPARING);
        } else if (order.getStatus() != DispenseStatus.PREPARING) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "dispense order is not waiting or preparing");
        }
        order.setStatus(DispenseStatus.PREPARED);
        order.setPreparedByStaffId(staffId(currentUser));
        order.setPreparedAt(LocalDateTime.now());
        order.setRemarks(mergeRemarks(order.getRemarks(), request == null ? null : request.remarks()));
        return toResponse(order, items(orderId));
    }

    @Transactional
    public DispenseOrderResponse complete(Long orderId, CurrentUserInfo currentUser, CompleteDispenseRequest request) {
        DispenseOrder order = requireOrder(orderId);
        if (order.getStatus() != DispenseStatus.PREPARED) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "dispense order is not prepared");
        }
        order.setStatus(DispenseStatus.DISPENSED);
        order.setDispensedByStaffId(staffId(currentUser));
        order.setDispensedAt(LocalDateTime.now());
        order.setRemarks(mergeRemarks(order.getRemarks(), request == null ? null : request.remarks()));
        List<DispenseItem> orderItems = items(orderId);
        publishDispenseCompleted(order, orderItems);
        return toResponse(order, orderItems);
    }

    private DispenseOrderResponse createWaitingOrder(ApplyPrescriptionPaidEventRequest request) {
        DispenseOrder order = new DispenseOrder();
        order.setDispenseNo("DP" + UUID.randomUUID().toString().replace("-", "").substring(0, 22));
        order.setStatus(DispenseStatus.WAITING);
        order.setPrescriptionId(request.prescriptionId());
        order.setPrescriptionNo(request.prescriptionNo());
        order.setMedicalOrderId(request.medicalOrderId());
        order.setVisitCaseId(request.visitCaseId());
        order.setRegistrationId(request.registrationId());
        order.setPatientId(request.patientId());
        order.setDoctorStaffId(request.doctorStaffId());
        order.setDepartmentId(request.departmentId());
        order.setChargeBillId(request.chargeBillId());
        order.setPaymentRecordId(request.paymentRecordId());
        order.setPaidAmount(request.paidAmount());
        order.setPaidAt(request.paidAt() == null ? LocalDateTime.now() : request.paidAt());
        dispenseOrderRepository.save(order);

        List<DispenseItem> orderItems = request.items().stream()
                .map(item -> toItem(order.getId(), item))
                .toList();
        dispenseItemRepository.saveAll(orderItems);
        return toResponse(order, orderItems);
    }

    private DispenseOrder requireOrder(Long orderId) {
        return dispenseOrderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    private List<DispenseItem> items(Long orderId) {
        return dispenseItemRepository.findByDispenseOrderIdOrderByIdAsc(orderId);
    }

    private DispenseItem toItem(Long orderId, DispenseItemRequest request) {
        DispenseItem item = new DispenseItem();
        item.setDispenseOrderId(orderId);
        item.setDrugId(request.drugId());
        item.setDrugName(request.drugName());
        item.setDosage(request.dosage());
        item.setUsageMethod(request.usageMethod());
        item.setFrequency(request.frequency());
        item.setDurationDays(request.durationDays());
        item.setQuantity(request.quantity());
        item.setUnitPrice(request.unitPrice());
        item.setAmount(request.amount() == null
                ? request.unitPrice().multiply(BigDecimal.valueOf(request.quantity()))
                : request.amount());
        item.setRemarks(request.remarks());
        return item;
    }

    private Long staffId(CurrentUserInfo currentUser) {
        return currentUser == null ? null : currentUser.getStaffId();
    }

    private String mergeRemarks(String existing, String next) {
        if (next == null || next.isBlank()) {
            return existing;
        }
        return existing == null || existing.isBlank() ? next : existing + "\n" + next;
    }

    private void publishDispenseCompleted(DispenseOrder order, List<DispenseItem> orderItems) {
        Map<String, Object> payload = orderPayload(order, orderItems);
        payload.put("dispensedAt", order.getDispensedAt().toString());
        outboxEventPublisher.publish("DispenseCompletedEvent", "DispenseOrder", order.getId(),
                order.getVersion(), "pharmacy.dispense.completed.v1", payload);
    }

    private Map<String, Object> orderPayload(DispenseOrder order, List<DispenseItem> orderItems) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("dispenseOrderId", order.getId());
        payload.put("dispenseNo", order.getDispenseNo());
        payload.put("prescriptionId", order.getPrescriptionId());
        payload.put("prescriptionNo", order.getPrescriptionNo());
        payload.put("medicalOrderId", order.getMedicalOrderId());
        payload.put("visitCaseId", order.getVisitCaseId());
        payload.put("registrationId", order.getRegistrationId());
        payload.put("patientId", order.getPatientId());
        payload.put("doctorStaffId", order.getDoctorStaffId());
        payload.put("departmentId", order.getDepartmentId());
        payload.put("chargeBillId", order.getChargeBillId());
        payload.put("paymentRecordId", order.getPaymentRecordId());
        payload.put("items", orderItems.stream().map(this::toItemResponse).toList());
        return payload;
    }

    private DispenseOrderResponse toResponse(DispenseOrder order, List<DispenseItem> orderItems) {
        return new DispenseOrderResponse(order.getId(), order.getDispenseNo(), order.getStatus(),
                order.getPrescriptionId(), order.getPrescriptionNo(), order.getMedicalOrderId(),
                order.getVisitCaseId(), order.getRegistrationId(), order.getPatientId(), order.getDoctorStaffId(),
                order.getDepartmentId(), order.getChargeBillId(), order.getPaymentRecordId(), order.getPaidAmount(),
                order.getPaidAt(), order.getPreparedByStaffId(), order.getPreparedAt(),
                order.getDispensedByStaffId(), order.getDispensedAt(), order.getRemarks(), order.getVersion(),
                orderItems.stream().map(this::toItemResponse).toList());
    }

    private DispenseItemResponse toItemResponse(DispenseItem item) {
        return new DispenseItemResponse(item.getId(), item.getDrugId(), item.getDrugName(), item.getDosage(),
                item.getUsageMethod(), item.getFrequency(), item.getDurationDays(), item.getQuantity(),
                item.getUnitPrice(), item.getAmount(), item.getRemarks());
    }
}
