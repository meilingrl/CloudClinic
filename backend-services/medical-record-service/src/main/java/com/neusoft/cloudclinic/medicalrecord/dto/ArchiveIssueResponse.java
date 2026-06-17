package com.neusoft.cloudclinic.medicalrecord.dto;

import com.neusoft.cloudclinic.medicalrecord.domain.ArchiveIssueSeverity;

public record ArchiveIssueResponse(ArchiveIssueSeverity severity, String code, String message) {
}
