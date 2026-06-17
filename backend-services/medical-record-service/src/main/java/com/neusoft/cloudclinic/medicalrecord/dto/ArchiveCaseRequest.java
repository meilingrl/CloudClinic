package com.neusoft.cloudclinic.medicalrecord.dto;

import jakarta.validation.constraints.NotNull;

public record ArchiveCaseRequest(@NotNull Long visitCaseId, ArchiveChecklistRequest checklist) {
}
