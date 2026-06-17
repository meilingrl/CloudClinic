package com.neusoft.cloudclinic.medicaltech.dto;

import com.neusoft.cloudclinic.medicaltech.domain.AiReportStatus;
import java.time.LocalDateTime;

public record AiPreliminaryReportResponse(
        Long id,
        Long taskId,
        String reportContent,
        String source,
        AiReportStatus status,
        String reviewComment,
        Long reviewedByStaffId,
        LocalDateTime reviewedAt,
        Long version) {
}
