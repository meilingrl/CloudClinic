package com.neusoft.cloudclinic.registration.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "registration", uniqueConstraints = {
        @UniqueConstraint(name = "uk_registration_no", columnNames = "registration_no")
}, indexes = {
        @Index(name = "idx_registration_patient_status", columnList = "patient_id,status"),
        @Index(name = "idx_registration_doctor_date", columnList = "doctor_profile_id,appointment_date"),
        @Index(name = "idx_registration_charge_bill", columnList = "charge_bill_id")
})
public class Registration extends BaseEntity {

    @Column(name = "registration_no", nullable = false, length = 32)
    private String registrationNo;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "pre_consultation_session_id")
    private Long preConsultationSessionId;

    @Column(name = "schedule_id")
    private Long scheduleId;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(name = "department_name", nullable = false, length = 128)
    private String departmentName;

    @Column(name = "doctor_profile_id", nullable = false)
    private Long doctorProfileId;

    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;

    @Column(name = "doctor_name", nullable = false, length = 128)
    private String doctorName;

    @Column(name = "doctor_title", length = 128)
    private String doctorTitle;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "time_slot", nullable = false, length = 64)
    private String timeSlot;

    @Column(name = "registration_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal registrationFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RegistrationStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 32)
    private RegistrationPaymentStatus paymentStatus;

    @Column(name = "charge_bill_id")
    private Long chargeBillId;

    @Column(name = "queue_ticket_id")
    private Long queueTicketId;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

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

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getPreConsultationSessionId() {
        return preConsultationSessionId;
    }

    public void setPreConsultationSessionId(Long preConsultationSessionId) {
        this.preConsultationSessionId = preConsultationSessionId;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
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

    public Long getDoctorProfileId() {
        return doctorProfileId;
    }

    public void setDoctorProfileId(Long doctorProfileId) {
        this.doctorProfileId = doctorProfileId;
    }

    public Long getDoctorStaffId() {
        return doctorStaffId;
    }

    public void setDoctorStaffId(Long doctorStaffId) {
        this.doctorStaffId = doctorStaffId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDoctorTitle() {
        return doctorTitle;
    }

    public void setDoctorTitle(String doctorTitle) {
        this.doctorTitle = doctorTitle;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public BigDecimal getRegistrationFee() {
        return registrationFee;
    }

    public void setRegistrationFee(BigDecimal registrationFee) {
        this.registrationFee = registrationFee;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }

    public RegistrationPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RegistrationPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Long getChargeBillId() {
        return chargeBillId;
    }

    public void setChargeBillId(Long chargeBillId) {
        this.chargeBillId = chargeBillId;
    }

    public Long getQueueTicketId() {
        return queueTicketId;
    }

    public void setQueueTicketId(Long queueTicketId) {
        this.queueTicketId = queueTicketId;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCompensationStatus() {
        return compensationStatus;
    }

    public void setCompensationStatus(String compensationStatus) {
        this.compensationStatus = compensationStatus;
    }

    public String getCompensationAction() {
        return compensationAction;
    }

    public void setCompensationAction(String compensationAction) {
        this.compensationAction = compensationAction;
    }

    public String getCompensationContext() {
        return compensationContext;
    }

    public void setCompensationContext(String compensationContext) {
        this.compensationContext = compensationContext;
    }

    public Integer getCompensationRetryCount() {
        return compensationRetryCount;
    }

    public void setCompensationRetryCount(Integer compensationRetryCount) {
        this.compensationRetryCount = compensationRetryCount;
    }

    public LocalDateTime getNextCompensationRetryAt() {
        return nextCompensationRetryAt;
    }

    public void setNextCompensationRetryAt(LocalDateTime nextCompensationRetryAt) {
        this.nextCompensationRetryAt = nextCompensationRetryAt;
    }
}
