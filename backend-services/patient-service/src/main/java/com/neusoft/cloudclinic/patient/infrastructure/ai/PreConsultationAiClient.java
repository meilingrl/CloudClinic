package com.neusoft.cloudclinic.patient.infrastructure.ai;

import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.TriageUrgency;
import com.neusoft.cloudclinic.patient.dto.PreConsultationMessageResponse;
import com.neusoft.cloudclinic.patient.dto.RecommendedDoctorSnapshot;
import com.neusoft.cloudclinic.patient.infrastructure.catalog.CatalogClient.CatalogDepartmentSnapshot;
import com.neusoft.cloudclinic.patient.infrastructure.catalog.CatalogClient.CatalogDoctorSnapshot;

import java.util.List;

public interface PreConsultationAiClient {
    AiFollowUpResponse askFollowUp(AiFollowUpRequest request);
    AiTriageResponse triage(AiTriageRequest request);

    record AiFollowUpRequest(Long sessionId, Long patientId, String promptVersion,
            List<PreConsultationMessageResponse> messages) {
    }

    record AiFollowUpResponse(String answer, String conversationSummary, String aiRecordId,
            String ragHitSummary, String promptVersion, AiCallStatus aiCallStatus, String degradedReason) {
    }

    record AiTriageRequest(Long sessionId, Long patientId, String chiefComplaint, String symptomDescription,
            String medicalHistory, String visitPurpose, List<PreConsultationMessageResponse> messages,
            List<CatalogDepartmentSnapshot> departments, List<CatalogDoctorSnapshot> doctors) {
    }

    record AiTriageResponse(Long departmentId, String departmentName, List<RecommendedDoctorSnapshot> recommendedDoctors,
            String reason, TriageUrgency urgency, String suggestedVisitType, String summary, String aiRecordId,
            String ragHitSummary, String promptVersion, AiCallStatus aiCallStatus, String degradedReason) {
    }
}
