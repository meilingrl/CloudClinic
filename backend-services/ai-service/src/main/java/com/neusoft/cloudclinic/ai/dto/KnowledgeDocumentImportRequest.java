package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record KnowledgeDocumentImportRequest(
        @NotBlank String title,
        AiScenario scenario,
        String sourceType,
        String sourceKey,
        String versionLabel,
        List<String> keywords,
        @NotBlank String content
) {
}
