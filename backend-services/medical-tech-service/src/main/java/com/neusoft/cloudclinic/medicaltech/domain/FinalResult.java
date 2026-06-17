package com.neusoft.cloudclinic.medicaltech.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "final_result")
public class FinalResult extends BaseEntity {
    @Column(name = "task_id", nullable = false)
    private Long taskId;
    @Column(name = "result_content", nullable = false, length = 4000)
    private String resultContent;
    @Column(name = "conclusion", length = 1000)
    private String conclusion;
    @Column(name = "confirmed_by_staff_id")
    private Long confirmedByStaffId;
    @Column(name = "confirmed_at", nullable = false)
    private LocalDateTime confirmedAt;

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getResultContent() { return resultContent; }
    public void setResultContent(String resultContent) { this.resultContent = resultContent; }
    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }
    public Long getConfirmedByStaffId() { return confirmedByStaffId; }
    public void setConfirmedByStaffId(Long confirmedByStaffId) { this.confirmedByStaffId = confirmedByStaffId; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
}
