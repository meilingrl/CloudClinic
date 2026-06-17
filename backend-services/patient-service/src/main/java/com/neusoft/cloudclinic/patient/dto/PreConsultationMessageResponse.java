package com.neusoft.cloudclinic.patient.dto;

import com.neusoft.cloudclinic.patient.domain.MessageRole;

public record PreConsultationMessageResponse(Long messageId, MessageRole role, String content, Integer turnNo,
        String promptVersion, String aiRecordId, String ragHitSummary) {
}
