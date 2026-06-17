package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;
import java.util.List;

public record KnowledgeDocumentResponse(
        Long id,
        String documentNo,
        String title,
        AiScenario scenario,
        String sourceType,
        String sourceKey,
        String versionLabel,
        int knowledgeVersion,
        List<String> keywords,
        boolean enabled,
        int chunkCount
) {
}
