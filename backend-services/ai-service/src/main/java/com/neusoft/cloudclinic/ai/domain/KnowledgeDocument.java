package com.neusoft.cloudclinic.ai.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "knowledge_document",
        uniqueConstraints = @UniqueConstraint(name = "uk_knowledge_document_no", columnNames = "document_no"),
        indexes = {
                @Index(name = "idx_knowledge_document_scenario", columnList = "scenario"),
                @Index(name = "idx_knowledge_document_source", columnList = "source_key"),
                @Index(name = "idx_knowledge_document_enabled", columnList = "enabled")
        })
public class KnowledgeDocument extends BaseEntity {

    @Column(name = "document_no", nullable = false, length = 40)
    private String documentNo;

    @Column(nullable = false, length = 160)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(length = 64)
    private AiScenario scenario;

    @Column(name = "source_type", length = 64)
    private String sourceType;

    @Column(name = "source_key", length = 128)
    private String sourceKey;

    @Column(name = "version_label", nullable = false, length = 64)
    private String versionLabel;

    @Column(name = "knowledge_version", nullable = false)
    private int knowledgeVersion;

    @Column(name = "keyword_text", columnDefinition = "TEXT")
    private String keywordText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private boolean enabled;

    public String getDocumentNo() {
        return documentNo;
    }

    public void setDocumentNo(String documentNo) {
        this.documentNo = documentNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public AiScenario getScenario() {
        return scenario;
    }

    public void setScenario(AiScenario scenario) {
        this.scenario = scenario;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceKey() {
        return sourceKey;
    }

    public void setSourceKey(String sourceKey) {
        this.sourceKey = sourceKey;
    }

    public String getVersionLabel() {
        return versionLabel;
    }

    public void setVersionLabel(String versionLabel) {
        this.versionLabel = versionLabel;
    }

    public int getKnowledgeVersion() {
        return knowledgeVersion;
    }

    public void setKnowledgeVersion(int knowledgeVersion) {
        this.knowledgeVersion = knowledgeVersion;
    }

    public String getKeywordText() {
        return keywordText;
    }

    public void setKeywordText(String keywordText) {
        this.keywordText = keywordText;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
