package com.neusoft.cloudclinic.treatment.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "treatment_manual_review_record")
public class TreatmentManualReviewRecord extends BaseEntity {
    @Column(name = "task_id", nullable = false)
    private Long taskId;
    @Column(name = "resolution", nullable = false, length = 64)
    private String resolution;
    @Column(name = "reason", nullable = false, length = 512)
    private String reason;
    @Column(name = "financial_reference", length = 128)
    private String financialReference;
    @Column(name = "allow_archive", nullable = false)
    private Boolean allowArchive;
    @Column(name = "resolved_by_staff_id")
    private Long resolvedByStaffId;
    @Column(name = "resolved_at", nullable = false)
    private LocalDateTime resolvedAt;

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getFinancialReference() { return financialReference; }
    public void setFinancialReference(String financialReference) { this.financialReference = financialReference; }
    public Boolean getAllowArchive() { return allowArchive; }
    public void setAllowArchive(Boolean allowArchive) { this.allowArchive = allowArchive; }
    public Long getResolvedByStaffId() { return resolvedByStaffId; }
    public void setResolvedByStaffId(Long resolvedByStaffId) { this.resolvedByStaffId = resolvedByStaffId; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
