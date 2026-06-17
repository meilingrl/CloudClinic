package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleTimeSlot;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ScheduleRequest {
    @NotNull
    private Long doctorProfileId;
    @NotNull
    private Long departmentId;
    @NotNull
    private LocalDate scheduleDate;
    @NotNull
    private ScheduleTimeSlot timeSlot;
    @NotNull
    @Min(0)
    private Integer totalQuota;
    private Integer remainingQuota;
    private BigDecimal registrationFee;
    private ScheduleStatus status = ScheduleStatus.OPEN;

    public Long getDoctorProfileId() { return doctorProfileId; }
    public void setDoctorProfileId(Long doctorProfileId) { this.doctorProfileId = doctorProfileId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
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
}
