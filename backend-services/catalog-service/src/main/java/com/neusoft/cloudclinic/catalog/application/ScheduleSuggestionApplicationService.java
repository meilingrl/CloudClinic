package com.neusoft.cloudclinic.catalog.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.Department;
import com.neusoft.cloudclinic.catalog.domain.DoctorProfile;
import com.neusoft.cloudclinic.catalog.domain.DoctorSchedule;
import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionDraft;
import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionItem;
import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleTimeSlot;
import com.neusoft.cloudclinic.catalog.domain.StaffProfile;
import com.neusoft.cloudclinic.catalog.domain.StaffStatus;
import com.neusoft.cloudclinic.catalog.dto.ScheduleSuggestionCreateRequest;
import com.neusoft.cloudclinic.catalog.dto.ScheduleSuggestionItemResponse;
import com.neusoft.cloudclinic.catalog.dto.ScheduleSuggestionResponse;
import com.neusoft.cloudclinic.catalog.repository.DepartmentRepository;
import com.neusoft.cloudclinic.catalog.repository.DoctorProfileRepository;
import com.neusoft.cloudclinic.catalog.repository.DoctorScheduleRepository;
import com.neusoft.cloudclinic.catalog.repository.ScheduleSuggestionDraftRepository;
import com.neusoft.cloudclinic.catalog.repository.ScheduleSuggestionItemRepository;
import com.neusoft.cloudclinic.catalog.repository.StaffProfileRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.domain.OperationAudit;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.OperationAuditRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleSuggestionApplicationService {

    private final ScheduleSuggestionDraftRepository draftRepository;
    private final ScheduleSuggestionItemRepository itemRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final DepartmentRepository departmentRepository;
    private final OperationAuditRepository operationAuditRepository;
    private final CatalogOutboxEventPublisher outboxEventPublisher;
    private final ObjectMapper objectMapper;

    public ScheduleSuggestionApplicationService(ScheduleSuggestionDraftRepository draftRepository,
            ScheduleSuggestionItemRepository itemRepository, DoctorScheduleRepository scheduleRepository,
            DoctorProfileRepository doctorProfileRepository, StaffProfileRepository staffProfileRepository,
            DepartmentRepository departmentRepository, OperationAuditRepository operationAuditRepository,
            CatalogOutboxEventPublisher outboxEventPublisher, ObjectMapper objectMapper) {
        this.draftRepository = draftRepository;
        this.itemRepository = itemRepository;
        this.scheduleRepository = scheduleRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.departmentRepository = departmentRepository;
        this.operationAuditRepository = operationAuditRepository;
        this.outboxEventPublisher = outboxEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ScheduleSuggestionResponse createScheduleSuggestion(ScheduleSuggestionCreateRequest request,
            CurrentUserInfo operator) {
        LocalDate start = requireDate(request.getStartDate(), "startDate 必填");
        LocalDate end = request.getEndDate() == null ? start : request.getEndDate();
        if (end.isBefore(start) || ChronoUnit.DAYS.between(start, end) > 14) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "AI 排班草案范围必须为 1-15 天");
        }
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        if (department.getStatus() != CatalogStatus.ENABLED) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "科室已停用");
        }
        List<Long> doctorIds = request.getDoctorProfileIds() == null || request.getDoctorProfileIds().isEmpty()
                ? doctorProfileRepository.findAll().stream().map(DoctorProfile::getId).toList()
                : request.getDoctorProfileIds();

        ScheduleSuggestionDraft draft = new ScheduleSuggestionDraft();
        draft.setDraftNo("SSD" + UUID.randomUUID().toString().replace("-", "").substring(0, 29));
        draft.setDepartmentId(department.getId());
        draft.setDepartmentName(department.getName());
        draft.setStartDate(start);
        draft.setEndDate(end);
        draft.setStatus(ScheduleSuggestionStatus.DRAFT);
        draft.setConstraintsJson(write(request.getConstraints() == null ? Map.of() : request.getConstraints()));
        draft.setCreatedByStaffId(staffId(operator));
        draftRepository.save(draft);

        List<ScheduleSuggestionItem> items = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            DoctorProfile doctor = doctorProfileRepository.findById(doctorId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
            StaffProfile staff = staffProfileRepository.findById(doctor.getStaffId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
            if (!Boolean.TRUE.equals(doctor.getCanRegister()) || staff.getStatus() != StaffStatus.ACTIVE
                    || !department.getId().equals(staff.getDepartmentId())) {
                continue;
            }
            LocalDate date = start;
            while (!date.isAfter(end)) {
                items.add(item(draft, doctor, staff, department, date, ScheduleTimeSlot.MORNING));
                items.add(item(draft, doctor, staff, department, date, ScheduleTimeSlot.AFTERNOON));
                date = date.plusDays(1);
            }
        }
        itemRepository.saveAll(items);
        audit("SCHEDULE_SUGGESTION_CREATED", draft, operator, "SUCCESS");
        return toResponse(draft, items);
    }

    @Transactional(readOnly = true)
    public List<ScheduleSuggestionResponse> list(Long departmentId) {
        List<ScheduleSuggestionDraft> drafts = departmentId == null
                ? draftRepository.findAll()
                : draftRepository.findByDepartmentIdOrderByCreatedAtDesc(departmentId);
        return drafts.stream().map(draft -> toResponse(draft,
                itemRepository.findByDraftIdOrderByScheduleDateAscTimeSlotAscDoctorProfileIdAsc(draft.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public ScheduleSuggestionResponse get(Long draftId) {
        ScheduleSuggestionDraft draft = draftRepository.findById(draftId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        return toResponse(draft, itemRepository.findByDraftIdOrderByScheduleDateAscTimeSlotAscDoctorProfileIdAsc(draftId));
    }

    @Transactional
    public ScheduleSuggestionResponse apply(Long draftId, CurrentUserInfo operator) {
        ScheduleSuggestionDraft draft = draftRepository.findById(draftId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        if (draft.getStatus() != ScheduleSuggestionStatus.DRAFT) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "草案已应用");
        }
        List<ScheduleSuggestionItem> items = itemRepository.findByDraftIdOrderByScheduleDateAscTimeSlotAscDoctorProfileIdAsc(draftId);
        for (ScheduleSuggestionItem item : items) {
            if (scheduleRepository.existsByDoctorProfileIdAndDepartmentIdAndScheduleDateAndTimeSlot(
                    item.getDoctorProfileId(), item.getDepartmentId(), item.getScheduleDate(), item.getTimeSlot())) {
                throw new BusinessException(ErrorCode.STATE_CONFLICT, "正式排班唯一约束冲突");
            }
        }
        for (ScheduleSuggestionItem item : items) {
            DoctorSchedule schedule = new DoctorSchedule();
            schedule.setDoctorProfileId(item.getDoctorProfileId());
            schedule.setStaffId(item.getStaffId());
            schedule.setDoctorName(item.getDoctorName());
            schedule.setDepartmentId(item.getDepartmentId());
            schedule.setDepartmentName(item.getDepartmentName());
            schedule.setScheduleDate(item.getScheduleDate());
            schedule.setTimeSlot(item.getTimeSlot());
            schedule.setTotalQuota(item.getTotalQuota());
            schedule.setRemainingQuota(item.getTotalQuota());
            schedule.setRegistrationFee(item.getRegistrationFee());
            schedule.setStatus(ScheduleStatus.OPEN);
            schedule.setSource("AI_SUGGESTION");
            scheduleRepository.save(schedule);
            item.setAppliedScheduleId(schedule.getId());
        }
        draft.setStatus(ScheduleSuggestionStatus.APPLIED);
        draft.setAppliedByStaffId(staffId(operator));
        draft.setAppliedAt(LocalDateTime.now());
        audit("SCHEDULE_SUGGESTION_APPLIED", draft, operator, "SUCCESS");
        outboxEventPublisher.publish("ScheduleSuggestionAppliedEvent", "ScheduleSuggestionDraft", draft.getId(),
                draft.getVersion(), "catalog.schedule-suggestion.applied.v1",
                Map.of("draftId", draft.getId(), "departmentId", draft.getDepartmentId(),
                        "appliedItemCount", items.size(), "appliedAt", draft.getAppliedAt().toString()));
        return toResponse(draft, items);
    }

    private ScheduleSuggestionItem item(ScheduleSuggestionDraft draft, DoctorProfile doctor, StaffProfile staff,
            Department department, LocalDate date, ScheduleTimeSlot slot) {
        ScheduleSuggestionItem item = new ScheduleSuggestionItem();
        item.setDraftId(draft.getId());
        item.setDoctorProfileId(doctor.getId());
        item.setStaffId(staff.getId());
        item.setDoctorName(staff.getName());
        item.setDepartmentId(department.getId());
        item.setDepartmentName(department.getName());
        item.setScheduleDate(date);
        item.setTimeSlot(slot);
        item.setTotalQuota(doctor.getConsultationCapacity() == null ? 20 : doctor.getConsultationCapacity());
        item.setRegistrationFee(doctor.getRegistrationFee());
        return item;
    }

    private ScheduleSuggestionResponse toResponse(ScheduleSuggestionDraft draft, List<ScheduleSuggestionItem> items) {
        return new ScheduleSuggestionResponse(draft.getId(), draft.getDraftNo(), draft.getDepartmentId(),
                draft.getDepartmentName(), draft.getStartDate(), draft.getEndDate(), draft.getStatus(),
                draft.getAiRecordId(), draft.getConstraintsJson(), draft.getCreatedByStaffId(),
                draft.getAppliedByStaffId(), draft.getAppliedAt(), items.stream().map(this::toItemResponse).toList());
    }

    private ScheduleSuggestionItemResponse toItemResponse(ScheduleSuggestionItem item) {
        return new ScheduleSuggestionItemResponse(item.getId(), item.getDoctorProfileId(), item.getStaffId(),
                item.getDoctorName(), item.getDepartmentId(), item.getDepartmentName(), item.getScheduleDate(),
                item.getTimeSlot(), item.getTotalQuota(), item.getRegistrationFee(), item.getAppliedScheduleId());
    }

    private LocalDate requireDate(LocalDate value, String message) {
        if (value == null) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, message);
        }
        return value;
    }

    private Long staffId(CurrentUserInfo operator) {
        return operator == null ? null : operator.getStaffId();
    }

    private void audit(String operationType, ScheduleSuggestionDraft draft, CurrentUserInfo operator, String result) {
        OperationAudit audit = new OperationAudit();
        audit.setOperationType(operationType);
        audit.setBusinessType("ScheduleSuggestionDraft");
        audit.setBusinessId(String.valueOf(draft.getId()));
        audit.setOperatorId(String.valueOf(staffId(operator) == null ? "system" : staffId(operator)));
        audit.setOperatorRole(operator == null ? null : operator.getActiveRole());
        audit.setDetailJson(write(Map.of("draftNo", draft.getDraftNo(), "status", draft.getStatus().name())));
        audit.setResult(result);
        operationAuditRepository.save(audit);
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "schedule suggestion serialize failed");
        }
    }
}
