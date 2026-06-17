package com.neusoft.cloudclinic.pharmacy.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "pharmacy_return_record")
public class PharmacyReturnRecord extends BaseEntity {
    @Column(name = "return_no", nullable = false, length = 40)
    private String returnNo;
    @Column(name = "dispense_order_id", nullable = false)
    private Long dispenseOrderId;
    @Column(name = "prescription_id", nullable = false)
    private Long prescriptionId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "charge_bill_id")
    private Long chargeBillId;
    @Column(name = "payment_record_id")
    private Long paymentRecordId;
    @Column(name = "refund_record_id")
    private Long refundRecordId;
    @Column(name = "reason", nullable = false, length = 512)
    private String reason;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private PharmacyReturnStatus status;
    @Column(name = "requested_by_staff_id")
    private Long requestedByStaffId;
    @Column(name = "requested_at")
    private LocalDateTime requestedAt;
    @Column(name = "completed_by_staff_id")
    private Long completedByStaffId;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public String getReturnNo() { return returnNo; }
    public void setReturnNo(String returnNo) { this.returnNo = returnNo; }
    public Long getDispenseOrderId() { return dispenseOrderId; }
    public void setDispenseOrderId(Long dispenseOrderId) { this.dispenseOrderId = dispenseOrderId; }
    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getChargeBillId() { return chargeBillId; }
    public void setChargeBillId(Long chargeBillId) { this.chargeBillId = chargeBillId; }
    public Long getPaymentRecordId() { return paymentRecordId; }
    public void setPaymentRecordId(Long paymentRecordId) { this.paymentRecordId = paymentRecordId; }
    public Long getRefundRecordId() { return refundRecordId; }
    public void setRefundRecordId(Long refundRecordId) { this.refundRecordId = refundRecordId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public PharmacyReturnStatus getStatus() { return status; }
    public void setStatus(PharmacyReturnStatus status) { this.status = status; }
    public Long getRequestedByStaffId() { return requestedByStaffId; }
    public void setRequestedByStaffId(Long requestedByStaffId) { this.requestedByStaffId = requestedByStaffId; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public Long getCompletedByStaffId() { return completedByStaffId; }
    public void setCompletedByStaffId(Long completedByStaffId) { this.completedByStaffId = completedByStaffId; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
