package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.AccountBindingStatus;
import com.neusoft.cloudclinic.patient.domain.ProfileStatus;

public record PatientRegisterResponse(Long patientId, String patientNo, ProfileStatus profileStatus,
        AccountBindingStatus accountBindingStatus, String bindingFailureReason) {
}
