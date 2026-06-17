package com.neusoft.cloudclinic.catalog.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public class DoctorRequest extends StaffRequest {
    private String specialty;
    private String introduction;
    @DecimalMin("0")
    private BigDecimal registrationFee;
    @DecimalMin("0")
    private Integer consultationCapacity;
    private Boolean canRegister = true;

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
