package com.neusoft.cloudclinic.medicaltech.dto;

import com.neusoft.cloudclinic.medicaltech.domain.AiReportStatus;
import java.time.LocalDateTime;

public record AiPreliminaryReportResponse(
        Long id,
        Long taskId,
        String reportContent,
        String source,
        Long aiRecordId,
        String aiRecordNo,
        String aiScenario,
        String structuredResultJson,
        AiReportStatus status,
        String reviewComment,
        Long reviewedByStaffId,
        LocalDateTime reviewedAt,
        Long version) {
}
