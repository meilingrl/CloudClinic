package com.neusoft.cloudclinic.patient.domain;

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
@Table(name = "pre_consultation_session", uniqueConstraints = @UniqueConstraint(name = "uk_preconsultation_session_no", columnNames = "session_no"),
        indexes = {
                @Index(name = "idx_preconsultation_patient_status", columnList = "patient_id,status"),
                @Index(name = "idx_preconsultation_registration", columnList = "registration_id"),
                @Index(name = "idx_preconsultation_visit_case", columnList = "visit_case_id")
        })
public class PreConsultationSession extends BaseEntity {

    @Column(name = "patient_id")
    private Long patientId;
    @Column(name = "session_no", nullable = false, length = 32)
    private String sessionNo;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private PreConsultationStatus status;
    @Column(name = "chief_complaint", length = 255)
    private String chiefComplaint;
    @Column(name = "symptom_description", columnDefinition = "TEXT")
    private String symptomDescription;
    @Column(name = "medical_history", columnDefinition = "TEXT")
    private String medicalHistory;
    @Column(name = "visit_purpose", length = 255)
    private String visitPurpose;
    @Column(name = "conversation_summary", columnDefinition = "TEXT")
    private String conversationSummary;
    @Column(name = "prompt_version", length = 64)
    private String promptVersion;
    @Enumerated(EnumType.STRING)
    @Column(name = "ai_call_status", length = 32)
    private AiCallStatus aiCallStatus;
    @Column(name = "ai_record_id", length = 64)
    private String aiRecordId;
    @Column(name = "ai_failure_reason", columnDefinition = "TEXT")
    private String aiFailureReason;
    @Column(name = "rag_hit_summary", columnDefinition = "TEXT")
    private String ragHitSummary;
    @Column(name = "recommended_department_id")
    private Long recommendedDepartmentId;
    @Column(name = "recommended_department_name", length = 128)
    private String recommendedDepartmentName;
    @Column(name = "recommended_doctor_profile_id")
    private Long recommendedDoctorProfileId;
    @Column(name = "recommended_doctor_staff_id")
    private Long recommendedDoctorStaffId;
    @Column(name = "recommended_doctor_name", length = 128)
    private String recommendedDoctorName;
    @Column(name = "recommended_doctor_title", length = 128)
    private String recommendedDoctorTitle;
    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", length = 32)
    private TriageUrgency urgency;
    @Column(name = "registration_id")
    private Long registrationId;
    @Column(name = "visit_case_id")
    private Long visitCaseId;
    @Column(name = "bound_registration_at")
    private LocalDateTime boundRegistrationAt;
    @Column(name = "bound_visit_at")
    private LocalDateTime boundVisitAt;
    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getSessionNo() { return sessionNo; }
    public void setSessionNo(String sessionNo) { this.sessionNo = sessionNo; }
    public PreConsultationStatus getStatus() { return status; }
    public void setStatus(PreConsultationStatus status) { this.status = status; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public String getSymptomDescription() { return symptomDescription; }
    public void setSymptomDescription(String symptomDescription) { this.symptomDescription = symptomDescription; }
    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
    public String getVisitPurpose() { return visitPurpose; }
    public void setVisitPurpose(String visitPurpose) { this.visitPurpose = visitPurpose; }
    public String getConversationSummary() { return conversationSummary; }
    public void setConversationSummary(String conversationSummary) { this.conversationSummary = conversationSummary; }
    public String getPromptVersion() { return promptVersion; }
    public void setPromptVersion(String promptVersion) { this.promptVersion = promptVersion; }
    public AiCallStatus getAiCallStatus() { return aiCallStatus; }
    public void setAiCallStatus(AiCallStatus aiCallStatus) { this.aiCallStatus = aiCallStatus; }
    public String getAiRecordId() { return aiRecordId; }
    public void setAiRecordId(String aiRecordId) { this.aiRecordId = aiRecordId; }
    public String getAiFailureReason() { return aiFailureReason; }
    public void setAiFailureReason(String aiFailureReason) { this.aiFailureReason = aiFailureReason; }
    public String getRagHitSummary() { return ragHitSummary; }
    public void setRagHitSummary(String ragHitSummary) { this.ragHitSummary = ragHitSummary; }
    public Long getRecommendedDepartmentId() { return recommendedDepartmentId; }
    public void setRecommendedDepartmentId(Long recommendedDepartmentId) { this.recommendedDepartmentId = recommendedDepartmentId; }
    public String getRecommendedDepartmentName() { return recommendedDepartmentName; }
    public void setRecommendedDepartmentName(String recommendedDepartmentName) { this.recommendedDepartmentName = recommendedDepartmentName; }
    public Long getRecommendedDoctorProfileId() { return recommendedDoctorProfileId; }
    public void setRecommendedDoctorProfileId(Long recommendedDoctorProfileId) { this.recommendedDoctorProfileId = recommendedDoctorProfileId; }
    public Long getRecommendedDoctorStaffId() { return recommendedDoctorStaffId; }
    public void setRecommendedDoctorStaffId(Long recommendedDoctorStaffId) { this.recommendedDoctorStaffId = recommendedDoctorStaffId; }
    public String getRecommendedDoctorName() { return recommendedDoctorName; }
    public void setRecommendedDoctorName(String recommendedDoctorName) { this.recommendedDoctorName = recommendedDoctorName; }
    public String getRecommendedDoctorTitle() { return recommendedDoctorTitle; }
    public void setRecommendedDoctorTitle(String recommendedDoctorTitle) { this.recommendedDoctorTitle = recommendedDoctorTitle; }
    public TriageUrgency getUrgency() { return urgency; }
    public void setUrgency(TriageUrgency urgency) { this.urgency = urgency; }
    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public LocalDateTime getBoundRegistrationAt() { return boundRegistrationAt; }
    public void setBoundRegistrationAt(LocalDateTime boundRegistrationAt) { this.boundRegistrationAt = boundRegistrationAt; }
    public LocalDateTime getBoundVisitAt() { return boundVisitAt; }
    public void setBoundVisitAt(LocalDateTime boundVisitAt) { this.boundVisitAt = boundVisitAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}
