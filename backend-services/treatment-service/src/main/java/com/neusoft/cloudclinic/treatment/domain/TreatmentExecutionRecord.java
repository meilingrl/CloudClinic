package com.neusoft.cloudclinic.treatment.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "treatment_execution_record")
public class TreatmentExecutionRecord extends BaseEntity {
    @Column(name = "task_id", nullable = false)
    private Long taskId;
    @Column(name = "execution_content", nullable = false, length = 2000)
    private String executionContent;
    @Column(name = "materials_used", length = 1000)
    private String materialsUsed;
    @Column(name = "operator_staff_id")
    private Long operatorStaffId;
    @Enumerated(EnumType.STRING)
    @Column(name = "record_status", nullable = false, length = 32)
    private TreatmentExecutionRecordStatus recordStatus = TreatmentExecutionRecordStatus.CONFIRMED;
    @Column(name = "corrected_by_record_id")
    private Long correctedByRecordId;
    @Column(name = "correction_reason", length = 512)
    private String correctionReason;
    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getExecutionContent() { return executionContent; }
    public void setExecutionContent(String executionContent) { this.executionContent = executionContent; }
    public String getMaterialsUsed() { return materialsUsed; }
    public void setMaterialsUsed(String materialsUsed) { this.materialsUsed = materialsUsed; }
    public Long getOperatorStaffId() { return operatorStaffId; }
    public void setOperatorStaffId(Long operatorStaffId) { this.operatorStaffId = operatorStaffId; }
    public TreatmentExecutionRecordStatus getRecordStatus() { return recordStatus; }
    public void setRecordStatus(TreatmentExecutionRecordStatus recordStatus) { this.recordStatus = recordStatus; }
    public Long getCorrectedByRecordId() { return correctedByRecordId; }
    public void setCorrectedByRecordId(Long correctedByRecordId) { this.correctedByRecordId = correctedByRecordId; }
    public String getCorrectionReason() { return correctionReason; }
    public void setCorrectionReason(String correctionReason) { this.correctionReason = correctionReason; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }
}
