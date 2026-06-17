package com.neusoft.cloudclinic.medicalrecord.domain;

public record ArchiveIssue(ArchiveIssueSeverity severity, String code, String message) {
}
