package com.neusoft.cloudclinic.outpatient.dto;

import jakarta.validation.constraints.NotBlank;

public record SaveInitialConsultationRequest(@NotBlank String chiefComplaint,
        String presentIllness, String physicalExam) {
}
