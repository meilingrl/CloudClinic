package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;

public record PromptTemplateResponse(
        Long id,
        AiScenario scenario,
        String templateVersion,
        String title,
        boolean active
) {
}
