package com.neusoft.cloudclinic.outpatient.dto;

import jakarta.validation.constraints.NotBlank;

public record SaveDiagnosisRequest(String diagnosisCode, @NotBlank String diagnosisName,
        boolean primaryDiagnosis) {
}
