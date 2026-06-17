package com.neusoft.cloudclinic.medicalrecord.dto;

import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecordDraftStatus;
import java.time.LocalDateTime;

public record MedicalRecordDraftResponse(
        Long id,
        String draftNo,
        Long visitCaseId,
        Long patientId,
        Long doctorStaffId,
        Long departmentId,
        String aiRecordId,
        String aiStreamSessionId,
        MedicalRecordDraftStatus status,
        String chiefComplaint,
        String presentIllness,
        String pastHistory,
        String physicalExam,
        String auxiliaryExamSummary,
        String treatmentSummary,
        String diagnosis,
        String treatmentAdvice,
        Boolean ragHit,
        Boolean aiDegraded,
        LocalDateTime finalWrittenAt,
        Long version) {
}
