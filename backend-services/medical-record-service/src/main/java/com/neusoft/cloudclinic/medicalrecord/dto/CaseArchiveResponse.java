package com.neusoft.cloudclinic.medicalrecord.dto;

import com.neusoft.cloudclinic.medicalrecord.domain.CaseArchiveStatus;
import java.time.LocalDateTime;
import java.util.List;

public record CaseArchiveResponse(
        Long id,
        String archiveNo,
        Long visitCaseId,
        Long medicalRecordId,
        Long patientId,
        Long doctorStaffId,
        CaseArchiveStatus status,
        List<ArchiveIssueResponse> blocking,
        List<ArchiveIssueResponse> warnings,
        Long archivedByStaffId,
        LocalDateTime archivedAt,
        Long version) {
}
