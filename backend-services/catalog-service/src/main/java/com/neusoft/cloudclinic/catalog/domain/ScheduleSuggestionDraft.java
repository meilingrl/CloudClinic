package com.neusoft.cloudclinic.catalog.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "schedule_suggestion_draft")
public class ScheduleSuggestionDraft extends BaseEntity {
    @Column(name = "draft_no", nullable = false, unique = true, length = 40)
    private String draftNo;
    @Column(name = "department_id", nullable = false)
    private Long departmentId;
    @Column(name = "department_name", nullable = false, length = 128)
    private String departmentName;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ScheduleSuggestionStatus status;
    @Column(name = "ai_record_id")
    private Long aiRecordId;
    @Column(name = "constraints_json", columnDefinition = "TEXT")
    private String constraintsJson;
    @Column(name = "created_by_staff_id")
    private Long createdByStaffId;
    @Column(name = "applied_by_staff_id")
    private Long appliedByStaffId;
    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    public String getDraftNo() { return draftNo; }
    public void setDraftNo(String draftNo) { this.draftNo = draftNo; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public ScheduleSuggestionStatus getStatus() { return status; }
    public void setStatus(ScheduleSuggestionStatus status) { this.status = status; }
    public Long getAiRecordId() { return aiRecordId; }
    public void setAiRecordId(Long aiRecordId) { this.aiRecordId = aiRecordId; }
    public String getConstraintsJson() { return constraintsJson; }
    public void setConstraintsJson(String constraintsJson) { this.constraintsJson = constraintsJson; }
    public Long getCreatedByStaffId() { return createdByStaffId; }
    public void setCreatedByStaffId(Long createdByStaffId) { this.createdByStaffId = createdByStaffId; }
    public Long getAppliedByStaffId() { return appliedByStaffId; }
    public void setAppliedByStaffId(Long appliedByStaffId) { this.appliedByStaffId = appliedByStaffId; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
}
