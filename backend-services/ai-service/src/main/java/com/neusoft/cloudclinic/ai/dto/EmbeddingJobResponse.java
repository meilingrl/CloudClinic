package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.EmbeddingJobStatus;

public record EmbeddingJobResponse(
        Long id,
        String jobNo,
        Long documentId,
        EmbeddingJobStatus status,
        int chunkCount,
        String indexVersion,
        String failureReason
) {
}
