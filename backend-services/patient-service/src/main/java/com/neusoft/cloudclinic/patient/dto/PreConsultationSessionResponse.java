package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.PreConsultationStatus;

import java.util.List;

public record PreConsultationSessionResponse(Long sessionId, String sessionNo, Long patientId,
        PreConsultationStatus status, String chiefComplaint, String symptomDescription, String medicalHistory,
        String visitPurpose, String conversationSummary, String promptVersion, AiCallStatus aiCallStatus,
        String aiRecordId, String ragHitSummary, Long registrationId, Long visitCaseId,
        List<PreConsultationMessageResponse> messages, TriageResultResponse triageResult) {
}
