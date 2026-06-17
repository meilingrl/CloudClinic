package com.neusoft.cloudclinic.pharmacy.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispense_order")
public class DispenseOrder extends BaseEntity {
    @Column(name = "dispense_no", nullable = false, length = 32)
    private String dispenseNo;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private DispenseStatus status;
    @Enumerated(EnumType.STRING)
    @Column(name = "return_status", nullable = false, length = 32)
    private PharmacyReturnStatus returnStatus = PharmacyReturnStatus.NONE;
    @Column(name = "prescription_id", nullable = false)
    private Long prescriptionId;
    @Column(name = "prescription_no", nullable = false, length = 32)
    private String prescriptionNo;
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
    @Column(name = "charge_bill_id")
    private Long chargeBillId;
    @Column(name = "payment_record_id")
    private Long paymentRecordId;
    @Column(name = "paid_amount", precision = 12, scale = 2)
    private BigDecimal paidAmount;
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
    @Column(name = "prepared_by_staff_id")
    private Long preparedByStaffId;
    @Column(name = "prepared_at")
    private LocalDateTime preparedAt;
    @Column(name = "dispensed_by_staff_id")
    private Long dispensedByStaffId;
    @Column(name = "dispensed_at")
    private LocalDateTime dispensedAt;
    @Column(name = "remarks", length = 512)
    private String remarks;

    public String getDispenseNo() { return dispenseNo; }
    public void setDispenseNo(String dispenseNo) { this.dispenseNo = dispenseNo; }
    public DispenseStatus getStatus() { return status; }
    public void setStatus(DispenseStatus status) { this.status = status; }
    public PharmacyReturnStatus getReturnStatus() { return returnStatus; }
    public void setReturnStatus(PharmacyReturnStatus returnStatus) { this.returnStatus = returnStatus; }
    public Long getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(Long prescriptionId) { this.prescriptionId = prescriptionId; }
    public String getPrescriptionNo() { return prescriptionNo; }
    public void setPrescriptionNo(String prescriptionNo) { this.prescriptionNo = prescriptionNo; }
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
    public Long getChargeBillId() { return chargeBillId; }
    public void setChargeBillId(Long chargeBillId) { this.chargeBillId = chargeBillId; }
    public Long getPaymentRecordId() { return paymentRecordId; }
    public void setPaymentRecordId(Long paymentRecordId) { this.paymentRecordId = paymentRecordId; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public Long getPreparedByStaffId() { return preparedByStaffId; }
    public void setPreparedByStaffId(Long preparedByStaffId) { this.preparedByStaffId = preparedByStaffId; }
    public LocalDateTime getPreparedAt() { return preparedAt; }
    public void setPreparedAt(LocalDateTime preparedAt) { this.preparedAt = preparedAt; }
    public Long getDispensedByStaffId() { return dispensedByStaffId; }
    public void setDispensedByStaffId(Long dispensedByStaffId) { this.dispensedByStaffId = dispensedByStaffId; }
    public LocalDateTime getDispensedAt() { return dispensedAt; }
    public void setDispensedAt(LocalDateTime dispensedAt) { this.dispensedAt = dispensedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
