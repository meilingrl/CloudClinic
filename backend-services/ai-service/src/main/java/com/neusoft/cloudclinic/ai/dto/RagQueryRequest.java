package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;
import jakarta.validation.constraints.NotBlank;

public record RagQueryRequest(
        AiScenario scenario,
        @NotBlank String keyword,
        Integer topK
) {
}
