package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.PreConsultationStatus;

public record RecentPreConsultationHint(Long sessionId, PreConsultationStatus status, String summary,
        Long registrationId, Long visitCaseId) {
}
