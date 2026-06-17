package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.AccountBindingStatus;
import com.neusoft.cloudclinic.patient.domain.PatientStatus;
import com.neusoft.cloudclinic.patient.domain.ProfileStatus;

public record PatientInfoResponse(Long patientId, String patientNo, String realName, String phone,
        PatientStatus status, ProfileStatus profileStatus, AccountBindingStatus accountBindingStatus,
        Long profileVersion, RecentPreConsultationHint recentPreConsultation, String registrationHint) {
}
