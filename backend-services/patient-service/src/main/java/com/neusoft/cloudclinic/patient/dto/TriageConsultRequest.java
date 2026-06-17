package com.neusoft.cloudclinic.patient.dto;

public record TriageConsultRequest(Long sessionId, String chiefComplaint, String symptomDescription,
        String medicalHistory, String visitPurpose) {
}
