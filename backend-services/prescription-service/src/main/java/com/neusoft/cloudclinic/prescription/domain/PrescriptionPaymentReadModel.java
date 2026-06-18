package com.neusoft.cloudclinic.prescription.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescription_payment_read_model")
public class PrescriptionPaymentReadModel extends BaseEntity {
    @Column(name = "prescription_id", nullable = false)
    private Long prescriptionId;
    @Column(name = "charge_bill_id")
    private Long chargeBillId;
    @Column(name = "payment_record_id")
    private Long paymentRecordId;
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 32)
    private PrescriptionPaymentStatus paymentStatus;
    @Column(name = "paid_amount", precision = 12, scale = 2)
    private BigDecimal paidAmount;
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
    @Column(name = "refund_record_id")
    private Long refundRecordId;
    @Enumerated(EnumType.STRING)
    @Column(name = "refund_status", nullable = false, length = 32)
    private PrescriptionRefundStatus refundStatus = PrescriptionRefundStatus.NONE;
    @Column(name = "refunded_amount", precision = 12, scale = 2)
    private BigDecimal refundedAmount;
    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;
    @Column(name = "refund_source_event_id", length = 64)
    private String refundSourceEventId;

    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }
    public Long getChargeBillId() { return chargeBillId; }
    public void setChargeBillId(Long chargeBillId) { this.chargeBillId = chargeBillId; }
    public Long getPaymentRecordId() { return paymentRecordId; }
    public void setPaymentRecordId(Long paymentRecordId) { this.paymentRecordId = paymentRecordId; }
    public PrescriptionPaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PrescriptionPaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public Long getRefundRecordId() { return refundRecordId; }
    public void setRefundRecordId(Long refundRecordId) { this.refundRecordId = refundRecordId; }
    public PrescriptionRefundStatus getRefundStatus() { return refundStatus; }
    public void setRefundStatus(PrescriptionRefundStatus refundStatus) { this.refundStatus = refundStatus; }
    public BigDecimal getRefundedAmount() { return refundedAmount; }
    public void setRefundedAmount(BigDecimal refundedAmount) { this.refundedAmount = refundedAmount; }
    public LocalDateTime getRefundedAt() { return refundedAt; }
    public void setRefundedAt(LocalDateTime refundedAt) { this.refundedAt = refundedAt; }
    public String getRefundSourceEventId() { return refundSourceEventId; }
    public void setRefundSourceEventId(String refundSourceEventId) { this.refundSourceEventId = refundSourceEventId; }
}
