package com.neusoft.cloudclinic.outpatient.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(name = "visit_case", uniqueConstraints = {
        @UniqueConstraint(name = "uk_visit_case_registration", columnNames = "registration_id")
}, indexes = {
        @Index(name = "idx_visit_patient", columnList = "patient_id"),
        @Index(name = "idx_visit_doctor_date", columnList = "doctor_profile_id,appointment_date")
})
public class VisitCase extends BaseEntity {

    @Column(name = "visit_no", nullable = false, length = 32, unique = true)
    private String visitNo;
    @Column(name = "registration_id", nullable = false)
    private Long registrationId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "department_id", nullable = false)
    private Long departmentId;
    @Column(name = "department_name", length = 128)
    private String departmentName;
    @Column(name = "doctor_profile_id", nullable = false)
    private Long doctorProfileId;
    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;
    @Column(name = "doctor_name", length = 128)
    private String doctorName;
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;
    @Column(name = "charge_bill_id")
    private Long chargeBillId;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private VisitCaseStatus status;

    public String getVisitNo() { return visitNo; }
    public void setVisitNo(String visitNo) { this.visitNo = visitNo; }
    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public Long getDoctorProfileId() { return doctorProfileId; }
    public void setDoctorProfileId(Long doctorProfileId) { this.doctorProfileId = doctorProfileId; }
    public Long getDoctorStaffId() { return doctorStaffId; }
    public void setDoctorStaffId(Long doctorStaffId) { this.doctorStaffId = doctorStaffId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }
    public Long getChargeBillId() { return chargeBillId; }
    public void setChargeBillId(Long chargeBillId) { this.chargeBillId = chargeBillId; }
    public VisitCaseStatus getStatus() { return status; }
    public void setStatus(VisitCaseStatus status) { this.status = status; }
}
