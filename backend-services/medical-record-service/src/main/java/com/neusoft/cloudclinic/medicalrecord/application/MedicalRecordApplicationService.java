package com.neusoft.cloudclinic.medicalrecord.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.medicalrecord.domain.ArchiveIssue;
import com.neusoft.cloudclinic.medicalrecord.domain.ArchiveIssueSeverity;
import com.neusoft.cloudclinic.medicalrecord.domain.CaseArchive;
import com.neusoft.cloudclinic.medicalrecord.domain.CaseArchiveStatus;
import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecord;
import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecordDraft;
import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecordDraftStatus;
import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecordStatus;
import com.neusoft.cloudclinic.medicalrecord.dto.ApplyAiFinalRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.ArchiveCaseRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.ArchiveChecklistRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.ArchiveIssueResponse;
import com.neusoft.cloudclinic.medicalrecord.dto.CaseArchiveResponse;
import com.neusoft.cloudclinic.medicalrecord.dto.GenerateMedicalRecordRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.MedicalRecordContentRequest;
import com.neusoft.cloudclinic.medicalrecord.dto.MedicalRecordDraftResponse;
import com.neusoft.cloudclinic.medicalrecord.dto.MedicalRecordResponse;
import com.neusoft.cloudclinic.medicalrecord.dto.SaveMedicalRecordRequest;
import com.neusoft.cloudclinic.medicalrecord.repository.CaseArchiveRepository;
import com.neusoft.cloudclinic.medicalrecord.repository.MedicalRecordDraftRepository;
import com.neusoft.cloudclinic.medicalrecord.repository.MedicalRecordRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicalRecordApplicationService {

    private static final TypeReference<List<ArchiveIssueResponse>> ISSUE_LIST_TYPE = new TypeReference<>() {
    };

    private final MedicalRecordDraftRepository draftRepository;
    private final MedicalRecordRepository recordRepository;
    private final CaseArchiveRepository archiveRepository;
    private final MedicalRecordOutboxEventPublisher outboxEventPublisher;
    private final ObjectMapper objectMapper;

    public MedicalRecordApplicationService(MedicalRecordDraftRepository draftRepository,
            MedicalRecordRepository recordRepository, CaseArchiveRepository archiveRepository,
            MedicalRecordOutboxEventPublisher outboxEventPublisher, ObjectMapper objectMapper) {
        this.draftRepository = draftRepository;
        this.recordRepository = recordRepository;
        this.archiveRepository = archiveRepository;
        this.outboxEventPublisher = outboxEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public MedicalRecordDraftResponse generateDraft(GenerateMedicalRecordRequest request) {
        MedicalRecordDraft draft = draftRepository.findTopByVisitCaseIdOrderByIdDesc(request.visitCaseId())
                .orElseGet(MedicalRecordDraft::new);
        if (draft.getId() == null) {
            draft.setDraftNo("MRD" + UUID.randomUUID().toString().replace("-", "").substring(0, 21));
        }
        draft.setVisitCaseId(request.visitCaseId());
        draft.setPatientId(request.patientId());
        draft.setDoctorStaffId(request.doctorStaffId());
        draft.setDepartmentId(request.departmentId());
        draft.setAiRecordId(request.aiRecordId());
        draft.setAiStreamSessionId(request.aiStreamSessionId());
        draft.setSourceSnapshot(request.sourceSnapshot());
        draft.setRagHit(Boolean.TRUE.equals(request.ragHit()));
        draft.setAiDegraded(Boolean.TRUE.equals(request.aiDegraded()));
        draft.setStatus(Boolean.TRUE.equals(request.aiDegraded())
                ? MedicalRecordDraftStatus.AI_DEGRADED : MedicalRecordDraftStatus.GENERATING);
        copyContent(request.content(), draft);
        draftRepository.save(draft);
        return toDraftResponse(draft);
    }

    @Transactional
    public MedicalRecordDraftResponse applyAiFinal(ApplyAiFinalRequest request) {
        MedicalRecordDraft draft = requireDraft(request.draftId());
        draft.setAiRecordId(request.aiRecordId() == null ? draft.getAiRecordId() : request.aiRecordId());
        draft.setRagHit(Boolean.TRUE.equals(request.ragHit()));
        draft.setAiDegraded(Boolean.TRUE.equals(request.aiDegraded()));
        draft.setStatus(Boolean.TRUE.equals(request.aiDegraded())
                ? MedicalRecordDraftStatus.AI_DEGRADED : MedicalRecordDraftStatus.READY);
        draft.setFinalWrittenAt(LocalDateTime.now());
        copyContent(request.content(), draft);
        return toDraftResponse(draft);
    }

    @Transactional
    public MedicalRecordResponse saveConfirmed(CurrentUserInfo currentUser, SaveMedicalRecordRequest request) {
        recordRepository.findByVisitCaseId(request.visitCaseId()).ifPresent(existing -> {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "medical record already confirmed");
        });
        MedicalRecordDraft draft = request.draftId() == null ? null : requireDraft(request.draftId());
        MedicalRecord record = new MedicalRecord();
        record.setRecordNo("MR" + UUID.randomUUID().toString().replace("-", "").substring(0, 22));
        record.setDraftId(request.draftId());
        record.setVisitCaseId(request.visitCaseId());
        record.setPatientId(request.patientId());
        record.setDoctorStaffId(request.doctorStaffId());
        record.setDepartmentId(request.departmentId());
        record.setStatus(MedicalRecordStatus.CONFIRMED);
        record.setConfirmedByStaffId(staffId(currentUser, request.doctorStaffId()));
        record.setConfirmedAt(LocalDateTime.now());
        copyContent(request.content(), record);
        recordRepository.save(record);
        if (draft != null) {
            draft.setStatus(MedicalRecordDraftStatus.CONFIRMED);
        }
        return toRecordResponse(record);
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> list(CurrentUserInfo currentUser, Long visitCaseId) {
        if (visitCaseId != null) {
            return recordRepository.findByVisitCaseIdOrderByCreatedAtDesc(visitCaseId).stream()
                    .map(this::toRecordResponse).toList();
        }
        if (currentUser == null || currentUser.getPatientId() == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        return recordRepository.findByPatientIdOrderByCreatedAtDesc(currentUser.getPatientId()).stream()
                .map(this::toRecordResponse).toList();
    }

    @Transactional(readOnly = true)
    public MedicalRecordResponse detail(Long recordId) {
        return toRecordResponse(recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND)));
    }

    @Transactional
    public CaseArchiveResponse checkArchive(Long visitCaseId, ArchiveChecklistRequest checklist) {
        MedicalRecord record = recordRepository.findByVisitCaseId(visitCaseId).orElse(null);
        List<ArchiveIssueResponse> blocking = blockingIssues(record, checklist);
        List<ArchiveIssueResponse> warnings = warningIssues(checklist);
        CaseArchive archive = archiveRepository.findByVisitCaseId(visitCaseId).orElseGet(CaseArchive::new);
        if (archive.getId() == null) {
            archive.setArchiveNo("CA" + UUID.randomUUID().toString().replace("-", "").substring(0, 22));
        }
        archive.setVisitCaseId(visitCaseId);
        archive.setMedicalRecordId(record == null ? null : record.getId());
        archive.setPatientId(record == null ? 0L : record.getPatientId());
        archive.setDoctorStaffId(record == null ? null : record.getDoctorStaffId());
        archive.setStatus(CaseArchiveStatus.CHECKED);
        archive.setBlockingJson(writeIssues(blocking));
        archive.setWarningJson(writeIssues(warnings));
        archiveRepository.save(archive);
        return toArchiveResponse(archive);
    }

    @Transactional
    public CaseArchiveResponse archive(CurrentUserInfo currentUser, ArchiveCaseRequest request) {
        CaseArchiveResponse checked = checkArchive(request.visitCaseId(), request.checklist());
        if (!checked.blocking().isEmpty()) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "case archive has blocking issues");
        }
        CaseArchive archive = archiveRepository.findByVisitCaseId(request.visitCaseId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        MedicalRecord record = requireRecordByVisit(request.visitCaseId());
        archive.setStatus(CaseArchiveStatus.ARCHIVED);
        archive.setArchivedByStaffId(staffId(currentUser, record.getDoctorStaffId()));
        archive.setArchivedAt(LocalDateTime.now());
        record.setStatus(MedicalRecordStatus.ARCHIVED);
        publishCaseArchived(archive, record);
        return toArchiveResponse(archive);
    }

    private List<ArchiveIssueResponse> blockingIssues(MedicalRecord record, ArchiveChecklistRequest checklist) {
        boolean paid = checklist == null || checklist.paymentCompleted();
        boolean refunding = checklist != null && checklist.refundInProgress();
        boolean resultDone = checklist == null || (checklist.medicalTechResultCompleted() && checklist.treatmentCompleted());
        boolean dispensed = checklist == null || checklist.dispenseCompleted();
        return java.util.stream.Stream.of(
                !paid ? issue(ArchiveIssueSeverity.BLOCKING, "UNPAID", "未支付费用") : null,
                refunding ? issue(ArchiveIssueSeverity.BLOCKING, "REFUND_IN_PROGRESS", "存在退款中费用") : null,
                !resultDone ? issue(ArchiveIssueSeverity.BLOCKING, "RESULT_NOT_COMPLETED", "检查/检验/处置结果未完成") : null,
                !dispensed ? issue(ArchiveIssueSeverity.BLOCKING, "DISPENSE_NOT_COMPLETED", "处方未发药") : null,
                record == null ? issue(ArchiveIssueSeverity.BLOCKING, "MEDICAL_RECORD_NOT_CONFIRMED", "病历未确认") : null)
                .filter(java.util.Objects::nonNull).toList();
    }

    private List<ArchiveIssueResponse> warningIssues(ArchiveChecklistRequest checklist) {
        if (checklist == null) {
            return List.of();
        }
        return java.util.stream.Stream.of(
                checklist.notificationFailed()
                        ? issue(ArchiveIssueSeverity.WARNING, "NOTIFICATION_FAILED", "通知投递失败") : null,
                checklist.aiDegraded() ? issue(ArchiveIssueSeverity.WARNING, "AI_DEGRADED", "AI 已降级") : null,
                checklist.ragMissed() ? issue(ArchiveIssueSeverity.WARNING, "RAG_MISSED", "RAG 未命中") : null)
                .filter(java.util.Objects::nonNull).toList();
    }

    private ArchiveIssueResponse issue(ArchiveIssueSeverity severity, String code, String message) {
        ArchiveIssue issue = new ArchiveIssue(severity, code, message);
        return new ArchiveIssueResponse(issue.severity(), issue.code(), issue.message());
    }

    private MedicalRecordDraft requireDraft(Long draftId) {
        return draftRepository.findById(draftId).orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    private MedicalRecord requireRecordByVisit(Long visitCaseId) {
        return recordRepository.findByVisitCaseId(visitCaseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STATE_CONFLICT, "medical record not confirmed"));
    }

    private Long staffId(CurrentUserInfo currentUser, Long fallback) {
        return currentUser == null || currentUser.getStaffId() == null ? fallback : currentUser.getStaffId();
    }

    private void copyContent(MedicalRecordContentRequest content, MedicalRecordDraft target) {
        if (content == null) {
            return;
        }
        target.setChiefComplaint(content.chiefComplaint());
        target.setPresentIllness(content.presentIllness());
        target.setPastHistory(content.pastHistory());
        target.setPhysicalExam(content.physicalExam());
        target.setAuxiliaryExamSummary(content.auxiliaryExamSummary());
        target.setTreatmentSummary(content.treatmentSummary());
        target.setDiagnosis(content.diagnosis());
        target.setTreatmentAdvice(content.treatmentAdvice());
    }

    private void copyContent(MedicalRecordContentRequest content, MedicalRecord target) {
        if (content == null) {
            return;
        }
        target.setChiefComplaint(content.chiefComplaint());
        target.setPresentIllness(content.presentIllness());
        target.setPastHistory(content.pastHistory());
        target.setPhysicalExam(content.physicalExam());
        target.setAuxiliaryExamSummary(content.auxiliaryExamSummary());
        target.setTreatmentSummary(content.treatmentSummary());
        target.setDiagnosis(content.diagnosis());
        target.setTreatmentAdvice(content.treatmentAdvice());
    }

    private void publishCaseArchived(CaseArchive archive, MedicalRecord record) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("archiveId", archive.getId());
        payload.put("archiveNo", archive.getArchiveNo());
        payload.put("visitCaseId", archive.getVisitCaseId());
        payload.put("medicalRecordId", record.getId());
        payload.put("patientId", record.getPatientId());
        payload.put("doctorStaffId", record.getDoctorStaffId());
        payload.put("archivedAt", archive.getArchivedAt().toString());
        payload.put("warnings", readIssues(archive.getWarningJson()));
        outboxEventPublisher.publish("CaseArchivedEvent", "CaseArchive", archive.getId(),
                archive.getVersion(), "medical-record.case.archived.v1", payload);
    }

    private String writeIssues(List<ArchiveIssueResponse> issues) {
        try {
            return objectMapper.writeValueAsString(issues);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "archive issues serialize failed");
        }
    }

    private List<ArchiveIssueResponse> readIssues(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, ISSUE_LIST_TYPE);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "archive issues parse failed");
        }
    }

    private MedicalRecordDraftResponse toDraftResponse(MedicalRecordDraft draft) {
        return new MedicalRecordDraftResponse(draft.getId(), draft.getDraftNo(), draft.getVisitCaseId(),
                draft.getPatientId(), draft.getDoctorStaffId(), draft.getDepartmentId(), draft.getAiRecordId(),
                draft.getAiStreamSessionId(), draft.getStatus(), draft.getChiefComplaint(), draft.getPresentIllness(),
                draft.getPastHistory(), draft.getPhysicalExam(), draft.getAuxiliaryExamSummary(),
                draft.getTreatmentSummary(), draft.getDiagnosis(), draft.getTreatmentAdvice(), draft.getRagHit(),
                draft.getAiDegraded(), draft.getFinalWrittenAt(), draft.getVersion());
    }

    private MedicalRecordResponse toRecordResponse(MedicalRecord record) {
        return new MedicalRecordResponse(record.getId(), record.getRecordNo(), record.getDraftId(),
                record.getVisitCaseId(), record.getPatientId(), record.getDoctorStaffId(), record.getDepartmentId(),
                record.getStatus(), record.getChiefComplaint(), record.getPresentIllness(), record.getPastHistory(),
                record.getPhysicalExam(), record.getAuxiliaryExamSummary(), record.getTreatmentSummary(),
                record.getDiagnosis(), record.getTreatmentAdvice(), record.getConfirmedByStaffId(),
                record.getConfirmedAt(), record.getVersion());
    }

    private CaseArchiveResponse toArchiveResponse(CaseArchive archive) {
        return new CaseArchiveResponse(archive.getId(), archive.getArchiveNo(), archive.getVisitCaseId(),
                archive.getMedicalRecordId(), archive.getPatientId(), archive.getDoctorStaffId(), archive.getStatus(),
                readIssues(archive.getBlockingJson()), readIssues(archive.getWarningJson()),
                archive.getArchivedByStaffId(), archive.getArchivedAt(), archive.getVersion());
    }
}
