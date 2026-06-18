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
@Table(name = "prescription")
public class Prescription extends BaseEntity {
    @Column(name = "prescription_no", nullable = false, length = 32)
    private String prescriptionNo;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private PrescriptionStatus status;
    @Column(name = "medical_order_id")
    private Long medicalOrderId;
    @Column(name = "visit_case_id", nullable = false)
    private Long visitCaseId;
    @Column(name = "registration_id")
    private Long registrationId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;
    @Column(name = "department_id")
    private Long departmentId;
    @Column(name = "diagnosis_summary", length = 1000)
    private String diagnosisSummary;
    @Column(name = "template_id")
    private Long templateId;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(name = "confirmed_ai_review_id")
    private Long confirmedAiReviewId;
    @Column(name = "manual_override_reason", length = 1000)
    private String manualOverrideReason;
    @Column(name = "approval_reference", length = 128)
    private String approvalReference;
    @Column(name = "charge_bill_id")
    private Long chargeBillId;
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
    @Column(name = "withdraw_reason", length = 512)
    private String withdrawReason;
    @Column(name = "compensation_status", length = 32)
    private String compensationStatus;
    @Column(name = "compensation_action", length = 64)
    private String compensationAction;
    @Column(name = "compensation_context", columnDefinition = "TEXT")
    private String compensationContext;
    @Column(name = "compensation_retry_count")
    private Integer compensationRetryCount;
    @Column(name = "next_compensation_retry_at")
    private LocalDateTime nextCompensationRetryAt;

    public String getPrescriptionNo() { return prescriptionNo; }
    public void setPrescriptionNo(String prescriptionNo) { this.prescriptionNo = prescriptionNo; }
    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus status) { this.status = status; }
    public Long getMedicalOrderId() { return medicalOrderId; }
    public void setMedicalOrderId(Long medicalOrderId) { this.medicalOrderId = medicalOrderId; }
    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDoctorStaffId() { return doctorStaffId; }
    public void setDoctorStaffId(Long doctorStaffId) { this.doctorStaffId = doctorStaffId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDiagnosisSummary() { return diagnosisSummary; }
    public void setDiagnosisSummary(String diagnosisSummary) { this.diagnosisSummary = diagnosisSummary; }
    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public Long getConfirmedAiReviewId() { return confirmedAiReviewId; }
    public void setConfirmedAiReviewId(Long confirmedAiReviewId) { this.confirmedAiReviewId = confirmedAiReviewId; }
    public String getManualOverrideReason() { return manualOverrideReason; }
    public void setManualOverrideReason(String manualOverrideReason) { this.manualOverrideReason = manualOverrideReason; }
    public String getApprovalReference() { return approvalReference; }
    public void setApprovalReference(String approvalReference) { this.approvalReference = approvalReference; }
    public Long getChargeBillId() { return chargeBillId; }
    public void setChargeBillId(Long chargeBillId) { this.chargeBillId = chargeBillId; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public LocalDateTime getWithdrawnAt() { return withdrawnAt; }
    public void setWithdrawnAt(LocalDateTime withdrawnAt) { this.withdrawnAt = withdrawnAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public String getWithdrawReason() { return withdrawReason; }
    public void setWithdrawReason(String withdrawReason) { this.withdrawReason = withdrawReason; }
    public String getCompensationStatus() { return compensationStatus; }
    public void setCompensationStatus(String compensationStatus) { this.compensationStatus = compensationStatus; }
    public String getCompensationAction() { return compensationAction; }
    public void setCompensationAction(String compensationAction) { this.compensationAction = compensationAction; }
    public String getCompensationContext() { return compensationContext; }
    public void setCompensationContext(String compensationContext) { this.compensationContext = compensationContext; }
    public Integer getCompensationRetryCount() { return compensationRetryCount; }
    public void setCompensationRetryCount(Integer compensationRetryCount) { this.compensationRetryCount = compensationRetryCount; }
    public LocalDateTime getNextCompensationRetryAt() { return nextCompensationRetryAt; }
    public void setNextCompensationRetryAt(LocalDateTime nextCompensationRetryAt) { this.nextCompensationRetryAt = nextCompensationRetryAt; }
}
