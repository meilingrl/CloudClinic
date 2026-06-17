package com.neusoft.cloudclinic.ai.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_interaction_record",
        uniqueConstraints = @UniqueConstraint(name = "uk_ai_record_no", columnNames = "record_no"),
        indexes = {
                @Index(name = "idx_ai_record_business", columnList = "business_type,business_id"),
                @Index(name = "idx_ai_record_scenario", columnList = "scenario")
        })
public class AiInteractionRecord extends BaseEntity {

    @Column(name = "record_no", nullable = false, length = 40)
    private String recordNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private AiScenario scenario;

    @Column(name = "business_type", length = 64)
    private String businessType;

    @Column(name = "business_id", length = 64)
    private String businessId;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "operator_staff_id")
    private Long operatorStaffId;

    @Column(name = "prompt_version", nullable = false, length = 32)
    private String promptVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AiCallMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AiCallStatus status;

    @Column(name = "input_snapshot", columnDefinition = "TEXT")
    private String inputSnapshot;

    @Column(name = "result_json", columnDefinition = "TEXT")
    private String resultJson;

    @Column(name = "warning_json", columnDefinition = "TEXT")
    private String warningJson;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @Column(name = "rag_hit")
    private boolean ragHit;

    @Column(name = "rag_summary", columnDefinition = "TEXT")
    private String ragSummary;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public String getRecordNo() {
        return recordNo;
    }

    public void setRecordNo(String recordNo) {
        this.recordNo = recordNo;
    }

    public AiScenario getScenario() {
        return scenario;
    }

    public void setScenario(AiScenario scenario) {
        this.scenario = scenario;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getOperatorStaffId() {
        return operatorStaffId;
    }

    public void setOperatorStaffId(Long operatorStaffId) {
        this.operatorStaffId = operatorStaffId;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public void setPromptVersion(String promptVersion) {
        this.promptVersion = promptVersion;
    }

    public AiCallMode getMode() {
        return mode;
    }

    public void setMode(AiCallMode mode) {
        this.mode = mode;
    }

    public AiCallStatus getStatus() {
        return status;
    }

    public void setStatus(AiCallStatus status) {
        this.status = status;
    }

    public String getInputSnapshot() {
        return inputSnapshot;
    }

    public void setInputSnapshot(String inputSnapshot) {
        this.inputSnapshot = inputSnapshot;
    }

    public String getResultJson() {
        return resultJson;
    }

    public void setResultJson(String resultJson) {
        this.resultJson = resultJson;
    }

    public String getWarningJson() {
        return warningJson;
    }

    public void setWarningJson(String warningJson) {
        this.warningJson = warningJson;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public void setMetadataJson(String metadataJson) {
        this.metadataJson = metadataJson;
    }

    public boolean isRagHit() {
        return ragHit;
    }

    public void setRagHit(boolean ragHit) {
        this.ragHit = ragHit;
    }

    public String getRagSummary() {
        return ragSummary;
    }

    public void setRagSummary(String ragSummary) {
        this.ragSummary = ragSummary;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
