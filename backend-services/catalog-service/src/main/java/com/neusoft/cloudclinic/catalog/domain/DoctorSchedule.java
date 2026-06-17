package com.neusoft.cloudclinic.catalog.domain;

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

@Entity
@Table(name = "doctor_schedule",
        uniqueConstraints = @UniqueConstraint(name = "uk_doctor_schedule_doctor_dept_date_slot",
                columnNames = {"doctor_profile_id", "department_id", "schedule_date", "time_slot"}),
        indexes = {
                @Index(name = "idx_doctor_schedule_available", columnList = "department_id, schedule_date, status"),
                @Index(name = "idx_doctor_schedule_doctor_date", columnList = "doctor_profile_id, schedule_date")
        })
public class DoctorSchedule extends BaseEntity {

    @Column(name = "doctor_profile_id", nullable = false)
    private Long doctorProfileId;
    @Column(name = "staff_id", nullable = false)
    private Long staffId;
    @Column(name = "doctor_name", length = 128, nullable = false)
    private String doctorName;
    @Column(name = "department_id", nullable = false)
    private Long departmentId;
    @Column(name = "department_name", length = 128, nullable = false)
    private String departmentName;
    @Column(name = "schedule_date", nullable = false)
    private LocalDate scheduleDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "time_slot", length = 32, nullable = false)
    private ScheduleTimeSlot timeSlot;
    @Column(name = "total_quota", nullable = false)
    private Integer totalQuota;
    @Column(name = "remaining_quota", nullable = false)
    private Integer remainingQuota;
    @Column(name = "registration_fee", precision = 10, scale = 2)
    private BigDecimal registrationFee;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private ScheduleStatus status;
    @Column(name = "source", length = 64)
    private String source;

    public Long getDoctorProfileId() { return doctorProfileId; }
    public void setDoctorProfileId(Long doctorProfileId) { this.doctorProfileId = doctorProfileId; }
    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public LocalDate getScheduleDate() { return scheduleDate; }
    public void setScheduleDate(LocalDate scheduleDate) { this.scheduleDate = scheduleDate; }
    public ScheduleTimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(ScheduleTimeSlot timeSlot) { this.timeSlot = timeSlot; }
    public Integer getTotalQuota() { return totalQuota; }
    public void setTotalQuota(Integer totalQuota) { this.totalQuota = totalQuota; }
    public Integer getRemainingQuota() { return remainingQuota; }
    public void setRemainingQuota(Integer remainingQuota) { this.remainingQuota = remainingQuota; }
    public BigDecimal getRegistrationFee() { return registrationFee; }
    public void setRegistrationFee(BigDecimal registrationFee) { this.registrationFee = registrationFee; }
    public ScheduleStatus getStatus() { return status; }
    public void setStatus(ScheduleStatus status) { this.status = status; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
