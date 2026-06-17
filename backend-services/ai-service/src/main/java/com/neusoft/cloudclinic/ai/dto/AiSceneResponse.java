package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiCallMode;
import com.neusoft.cloudclinic.ai.domain.AiCallStatus;
import com.neusoft.cloudclinic.ai.domain.AiScenario;
import java.util.List;
import java.util.Map;

public record AiSceneResponse(
        Long aiRecordId,
        String aiRecordNo,
        AiScenario scenario,
        AiCallStatus status,
        AiCallMode mode,
        String promptVersion,
        boolean ragHit,
        Map<String, Object> result,
        List<String> warnings,
        Map<String, Object> metadata
) {
}
