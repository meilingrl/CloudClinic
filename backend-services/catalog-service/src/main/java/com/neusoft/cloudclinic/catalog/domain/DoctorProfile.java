package com.neusoft.cloudclinic.catalog.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "doctor_profile",
        uniqueConstraints = @UniqueConstraint(name = "uk_doctor_profile_staff_id", columnNames = "staff_id"),
        indexes = @Index(name = "idx_doctor_profile_can_register", columnList = "can_register"))
public class DoctorProfile extends BaseEntity {

    @Column(name = "staff_id", nullable = false)
    private Long staffId;
    @Column(name = "specialty", length = 256)
    private String specialty;
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;
    @Column(name = "registration_fee", precision = 10, scale = 2)
    private BigDecimal registrationFee;
    @Column(name = "consultation_capacity")
    private Integer consultationCapacity;
    @Column(name = "can_register")
    private Boolean canRegister;

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }
    public BigDecimal getRegistrationFee() { return registrationFee; }
    public void setRegistrationFee(BigDecimal registrationFee) { this.registrationFee = registrationFee; }
    public Integer getConsultationCapacity() { return consultationCapacity; }
    public void setConsultationCapacity(Integer consultationCapacity) { this.consultationCapacity = consultationCapacity; }
    public Boolean getCanRegister() { return canRegister; }
    public void setCanRegister(Boolean canRegister) { this.canRegister = canRegister; }
}
