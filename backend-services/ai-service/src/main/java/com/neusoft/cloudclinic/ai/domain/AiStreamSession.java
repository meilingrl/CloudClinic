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
@Table(name = "ai_stream_session",
        uniqueConstraints = @UniqueConstraint(name = "uk_ai_stream_session_no", columnNames = "session_no"),
        indexes = @Index(name = "idx_ai_stream_record", columnList = "ai_record_id"))
public class AiStreamSession extends BaseEntity {

    @Column(name = "session_no", nullable = false, length = 40)
    private String sessionNo;

    @Column(name = "ai_record_id", nullable = false)
    private Long aiRecordId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private AiScenario scenario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AiStreamStatus status;

    @Column(name = "stream_access_token", nullable = false, length = 64)
    private String streamAccessToken;

    @Column(name = "final_result", columnDefinition = "TEXT")
    private String finalResult;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public String getSessionNo() {
        return sessionNo;
    }

    public void setSessionNo(String sessionNo) {
        this.sessionNo = sessionNo;
    }

    public Long getAiRecordId() {
        return aiRecordId;
    }

    public void setAiRecordId(Long aiRecordId) {
        this.aiRecordId = aiRecordId;
    }

    public AiScenario getScenario() {
        return scenario;
    }

    public void setScenario(AiScenario scenario) {
        this.scenario = scenario;
    }

    public AiStreamStatus getStatus() {
        return status;
    }

    public void setStatus(AiStreamStatus status) {
        this.status = status;
    }

    public String getStreamAccessToken() {
        return streamAccessToken;
    }

    public void setStreamAccessToken(String streamAccessToken) {
        this.streamAccessToken = streamAccessToken;
    }

    public String getFinalResult() {
        return finalResult;
    }

    public void setFinalResult(String finalResult) {
        this.finalResult = finalResult;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
