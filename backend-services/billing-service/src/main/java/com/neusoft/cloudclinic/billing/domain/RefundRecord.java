package com.neusoft.cloudclinic.billing.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_record")
public class RefundRecord extends BaseEntity {

    @Column(name = "refund_no", nullable = false, length = 40)
    private String refundNo;

    @Column(name = "charge_bill_id", nullable = false)
    private Long chargeBillId;

    @Column(name = "payment_record_id")
    private Long paymentRecordId;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 32)
    private BillingBusinessType businessType;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RefundStatus status;

    @Column(name = "reason", length = 512)
    private String reason;

    @Column(name = "reject_reason", length = 512)
    private String rejectReason;

    @Column(name = "manual_close_reason", length = 512)
    private String manualCloseReason;

    @Column(name = "allow_archive")
    private Boolean allowArchive;

    @Column(name = "operator_id", length = 64)
    private String operatorId;

    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public Long getChargeBillId() {
        return chargeBillId;
    }

    public void setChargeBillId(Long chargeBillId) {
        this.chargeBillId = chargeBillId;
    }

    public Long getPaymentRecordId() {
        return paymentRecordId;
    }

    public void setPaymentRecordId(Long paymentRecordId) {
        this.paymentRecordId = paymentRecordId;
    }

    public BillingBusinessType getBusinessType() {
        return businessType;
    }

    public void setBusinessType(BillingBusinessType businessType) {
        this.businessType = businessType;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public RefundStatus getStatus() {
        return status;
    }

    public void setStatus(RefundStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public String getManualCloseReason() {
        return manualCloseReason;
    }

    public void setManualCloseReason(String manualCloseReason) {
        this.manualCloseReason = manualCloseReason;
    }

    public Boolean getAllowArchive() {
        return allowArchive;
    }

    public void setAllowArchive(Boolean allowArchive) {
        this.allowArchive = allowArchive;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }
}
