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
@Table(name = "knowledge_chunk",
        uniqueConstraints = @UniqueConstraint(name = "uk_knowledge_chunk_no", columnNames = "chunk_no"),
        indexes = {
                @Index(name = "idx_knowledge_chunk_document", columnList = "document_id"),
                @Index(name = "idx_knowledge_chunk_scenario", columnList = "scenario"),
                @Index(name = "idx_knowledge_chunk_index", columnList = "index_version")
        })
public class KnowledgeChunk extends BaseEntity {

    @Column(name = "chunk_no", nullable = false, length = 40)
    private String chunkNo;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "sequence_no", nullable = false)
    private int sequenceNo;

    @Enumerated(EnumType.STRING)
    @Column(length = 64)
    private AiScenario scenario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "keyword_text", columnDefinition = "TEXT")
    private String keywordText;

    @Column(name = "embedding_json", columnDefinition = "TEXT")
    private String embeddingJson;

    @Column(name = "index_version", length = 64)
    private String indexVersion;

    @Column(nullable = false)
    private boolean enabled;

    public String getChunkNo() {
        return chunkNo;
    }

    public void setChunkNo(String chunkNo) {
        this.chunkNo = chunkNo;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public int getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(int sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public AiScenario getScenario() {
        return scenario;
    }

    public void setScenario(AiScenario scenario) {
        this.scenario = scenario;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getKeywordText() {
        return keywordText;
    }

    public void setKeywordText(String keywordText) {
        this.keywordText = keywordText;
    }

    public String getEmbeddingJson() {
        return embeddingJson;
    }

    public void setEmbeddingJson(String embeddingJson) {
        this.embeddingJson = embeddingJson;
    }

    public String getIndexVersion() {
        return indexVersion;
    }

    public void setIndexVersion(String indexVersion) {
        this.indexVersion = indexVersion;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
