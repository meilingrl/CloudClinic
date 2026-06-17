package com.neusoft.cloudclinic.outpatient.dto;

public record DiagnosisResponse(Long id, Long visitCaseId, String diagnosisCode,
        String diagnosisName, boolean primaryDiagnosis, Long doctorStaffId, Long version) {
}
