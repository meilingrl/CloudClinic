package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.Gender;
import com.neusoft.cloudclinic.patient.domain.IdDocumentType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record PatientProfileUpdateRequest(@NotBlank String realName, Gender gender, LocalDate birthDate,
        @NotBlank String phone, String email, IdDocumentType idDocumentType, String idDocumentNo, String address,
        String emergencyContactName, String emergencyContactPhone, Long expectedProfileVersion) {
}
