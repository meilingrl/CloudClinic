package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.TriageUrgency;

import java.util.List;

public record TriageResultResponse(Long sessionId, Long departmentId, String departmentName,
        List<RecommendedDoctorSnapshot> recommendedDoctors, String reason, TriageUrgency urgency,
        String suggestedVisitType, String summary, String aiRecordId, AiCallStatus aiCallStatus,
        String promptVersion, String ragHitSummary) {
}
