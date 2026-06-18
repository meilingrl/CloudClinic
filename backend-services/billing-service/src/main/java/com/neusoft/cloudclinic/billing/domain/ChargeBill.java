package com.neusoft.cloudclinic.billing.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "charge_bill", uniqueConstraints = {
        @UniqueConstraint(name = "uk_charge_bill_no", columnNames = "bill_no"),
        @UniqueConstraint(name = "uk_charge_bill_business", columnNames = {"business_type", "business_id"})
}, indexes = {
        @Index(name = "idx_charge_bill_patient_status", columnList = "patient_id,status"),
        @Index(name = "idx_charge_bill_business_status", columnList = "business_type,business_id,status")
})
public class ChargeBill extends BaseEntity {

    @Column(name = "bill_no", nullable = false, length = 32)
    private String billNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 32)
    private BillingBusinessType businessType;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "refunded_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ChargeBillStatus status;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "source_service", length = 64)
    private String sourceService;

    @Column(name = "medical_order_id")
    private Long medicalOrderId;

    @Column(name = "visit_case_id")
    private Long visitCaseId;

    @Column(name = "registration_id")
    private Long registrationId;

    @Column(name = "item_id")
    private Long itemId;

    @Column(name = "item_name", length = 256)
    private String itemName;

    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;

    @Column(name = "doctor_profile_id")
    private Long doctorProfileId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "department_name", length = 128)
    private String departmentName;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(BigDecimal refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public ChargeBillStatus getStatus() {
        return status;
    }

    public void setStatus(ChargeBillStatus status) {
        this.status = status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public Long getMedicalOrderId() {
        return medicalOrderId;
    }

    public void setMedicalOrderId(Long medicalOrderId) {
        this.medicalOrderId = medicalOrderId;
    }

    public Long getVisitCaseId() {
        return visitCaseId;
    }

    public void setVisitCaseId(Long visitCaseId) {
        this.visitCaseId = visitCaseId;
    }

    public Long getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId) {
        this.registrationId = registrationId;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Long getDoctorStaffId() {
        return doctorStaffId;
    }

    public void setDoctorStaffId(Long doctorStaffId) {
        this.doctorStaffId = doctorStaffId;
    }

    public Long getDoctorProfileId() {
        return doctorProfileId;
    }

    public void setDoctorProfileId(Long doctorProfileId) {
        this.doctorProfileId = doctorProfileId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
}
