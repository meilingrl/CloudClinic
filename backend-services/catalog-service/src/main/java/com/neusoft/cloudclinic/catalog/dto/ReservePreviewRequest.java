package com.neusoft.cloudclinic.catalog.dto;

import jakarta.validation.constraints.NotNull;

public class ReservePreviewRequest {
    @NotNull
    private Long patientId;
    private Long registrationId;
    private String tenant;

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public String getTenant() { return tenant; }
    public void setTenant(String tenant) { this.tenant = tenant; }
}
