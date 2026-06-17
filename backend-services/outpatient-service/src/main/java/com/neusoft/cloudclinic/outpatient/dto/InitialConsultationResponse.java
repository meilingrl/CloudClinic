package com.neusoft.cloudclinic.outpatient.dto;

public record InitialConsultationResponse(Long id, Long visitCaseId, String chiefComplaint,
        String presentIllness, String physicalExam, Long version) {
}
