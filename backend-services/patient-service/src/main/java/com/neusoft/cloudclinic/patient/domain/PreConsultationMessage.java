package com.neusoft.cloudclinic.patient.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "pre_consultation_message", indexes = @Index(name = "idx_preconsultation_message_session_turn", columnList = "session_id,turn_no"))
public class PreConsultationMessage extends BaseEntity {

    @Column(name = "session_id", nullable = false)
    private Long sessionId;
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private MessageRole role;
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    @Column(name = "turn_no")
    private Integer turnNo;
    @Column(name = "prompt_version", length = 64)
    private String promptVersion;
    @Column(name = "ai_record_id", length = 64)
    private String aiRecordId;
    @Column(name = "rag_hit_summary", columnDefinition = "TEXT")
    private String ragHitSummary;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public MessageRole getRole() { return role; }
    public void setRole(MessageRole role) { this.role = role; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getTurnNo() { return turnNo; }
    public void setTurnNo(Integer turnNo) { this.turnNo = turnNo; }
    public String getPromptVersion() { return promptVersion; }
    public void setPromptVersion(String promptVersion) { this.promptVersion = promptVersion; }
    public String getAiRecordId() { return aiRecordId; }
    public void setAiRecordId(String aiRecordId) { this.aiRecordId = aiRecordId; }
    public String getRagHitSummary() { return ragHitSummary; }
    public void setRagHitSummary(String ragHitSummary) { this.ragHitSummary = ragHitSummary; }
}
