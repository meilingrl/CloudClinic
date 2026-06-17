package com.neusoft.cloudclinic.medicalrecord.dto;

public record MedicalRecordContentRequest(
        String chiefComplaint,
        String presentIllness,
        String pastHistory,
        String physicalExam,
        String auxiliaryExamSummary,
        String treatmentSummary,
        String diagnosis,
        String treatmentAdvice) {
}
