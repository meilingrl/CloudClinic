package com.neusoft.cloudclinic.patient.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "triage_result", indexes = {
        @Index(name = "idx_triage_session", columnList = "session_id"),
        @Index(name = "idx_triage_patient", columnList = "patient_id")
})
public class TriageResult extends BaseEntity {

    @Column(name = "session_id")
    private Long sessionId;
    @Column(name = "patient_id")
    private Long patientId;
    @Column(name = "department_id")
    private Long departmentId;
    @Column(name = "department_name", length = 128)
    private String departmentName;
    @Column(name = "department_reason", columnDefinition = "TEXT")
    private String departmentReason;
    @Column(name = "doctor_snapshots_json", columnDefinition = "TEXT")
    private String doctorSnapshotsJson;
    @Column(name = "recommendation_reason", columnDefinition = "TEXT")
    private String recommendationReason;
    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", length = 32)
    private TriageUrgency urgency;
    @Column(name = "suggested_visit_type", length = 128)
    private String suggestedVisitType;
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;
    @Column(name = "ai_record_id", length = 64)
    private String aiRecordId;
    @Enumerated(EnumType.STRING)
    @Column(name = "ai_call_status", length = 32)
    private AiCallStatus aiCallStatus;
    @Column(name = "prompt_version", length = 64)
    private String promptVersion;
    @Column(name = "rag_hit_summary", columnDefinition = "TEXT")
    private String ragHitSummary;
    @Column(name = "degraded_reason", columnDefinition = "TEXT")
    private String degradedReason;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getDepartmentReason() { return departmentReason; }
    public void setDepartmentReason(String departmentReason) { this.departmentReason = departmentReason; }
    public String getDoctorSnapshotsJson() { return doctorSnapshotsJson; }
    public void setDoctorSnapshotsJson(String doctorSnapshotsJson) { this.doctorSnapshotsJson = doctorSnapshotsJson; }
    public String getRecommendationReason() { return recommendationReason; }
    public void setRecommendationReason(String recommendationReason) { this.recommendationReason = recommendationReason; }
    public TriageUrgency getUrgency() { return urgency; }
    public void setUrgency(TriageUrgency urgency) { this.urgency = urgency; }
    public String getSuggestedVisitType() { return suggestedVisitType; }
    public void setSuggestedVisitType(String suggestedVisitType) { this.suggestedVisitType = suggestedVisitType; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getAiRecordId() { return aiRecordId; }
    public void setAiRecordId(String aiRecordId) { this.aiRecordId = aiRecordId; }
    public AiCallStatus getAiCallStatus() { return aiCallStatus; }
    public void setAiCallStatus(AiCallStatus aiCallStatus) { this.aiCallStatus = aiCallStatus; }
    public String getPromptVersion() { return promptVersion; }
    public void setPromptVersion(String promptVersion) { this.promptVersion = promptVersion; }
    public String getRagHitSummary() { return ragHitSummary; }
    public void setRagHitSummary(String ragHitSummary) { this.ragHitSummary = ragHitSummary; }
    public String getDegradedReason() { return degradedReason; }
    public void setDegradedReason(String degradedReason) { this.degradedReason = degradedReason; }
}
