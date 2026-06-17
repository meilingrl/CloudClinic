package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.ProfileStatus;

import java.util.List;
import java.util.Set;

public record PatientLoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn,
        String activeRole, Set<String> roles, long permissionsVersion, long tokenVersion, Long patientId,
        ProfileStatus profileStatus, List<String> profileCompletionHints) {
}
