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
@Table(name = "pre_consultation_binding", uniqueConstraints = {
        @UniqueConstraint(name = "uk_binding_registration", columnNames = "registration_id"),
        @UniqueConstraint(name = "uk_binding_visit_case", columnNames = "visit_case_id")
}, indexes = {
        @Index(name = "idx_binding_session", columnList = "session_id"),
        @Index(name = "idx_binding_patient", columnList = "patient_id")
})
public class PreConsultationBinding extends BaseEntity {

    @Column(name = "session_id")
    private Long sessionId;
    @Column(name = "patient_id")
    private Long patientId;
    @Column(name = "registration_id")
    private Long registrationId;
    @Column(name = "visit_case_id")
    private Long visitCaseId;
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", length = 32)
    private BindingTargetType targetType;
    @Column(name = "bound_at")
    private LocalDateTime boundAt;
    @Column(name = "bound_by_service", length = 64)
    private String boundByService;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getRegistrationId() { return registrationId; }
    public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public BindingTargetType getTargetType() { return targetType; }
    public void setTargetType(BindingTargetType targetType) { this.targetType = targetType; }
    public LocalDateTime getBoundAt() { return boundAt; }
    public void setBoundAt(LocalDateTime boundAt) { this.boundAt = boundAt; }
    public String getBoundByService() { return boundByService; }
    public void setBoundByService(String boundByService) { this.boundByService = boundByService; }
}
