package com.neusoft.cloudclinic.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class DisableAccountRequest {

    @NotBlank
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
