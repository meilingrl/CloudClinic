package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;
import java.util.List;
import java.util.Map;

public record RagQueryResponse(
        AiScenario scenario,
        String keyword,
        boolean hit,
        List<String> warnings,
        List<RagChunkHitResponse> hits,
        Map<String, Object> metadata
) {
}
