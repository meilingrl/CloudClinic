package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiScenario;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record AiStreamCreateRequest(
        @NotNull AiScenario scenario,
        String businessType,
        String businessId,
        Long patientId,
        Long operatorStaffId,
        Map<String, Object> input
) {
}
