package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;

public record KnowledgeChunkResponse(
        Long id,
        String chunkNo,
        Long documentId,
        int sequenceNo,
        AiScenario scenario,
        String content,
        String keywordText,
        String indexVersion,
        boolean enabled
) {
}
