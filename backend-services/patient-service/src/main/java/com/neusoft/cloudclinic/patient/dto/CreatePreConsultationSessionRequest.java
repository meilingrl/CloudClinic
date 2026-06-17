package com.neusoft.cloudclinic.patient.dto;

public record CreatePreConsultationSessionRequest(String chiefComplaint, String symptomDescription,
        String medicalHistory, String visitPurpose) {
}
