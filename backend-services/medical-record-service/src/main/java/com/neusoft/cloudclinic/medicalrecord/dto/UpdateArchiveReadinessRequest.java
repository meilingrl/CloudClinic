package com.neusoft.cloudclinic.medicalrecord.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record UpdateArchiveReadinessRequest(
        @NotNull Long visitCaseId,
        Boolean paymentCompleted,
        Boolean refundInProgress,
        Boolean medicalTechResultCompleted,
        Boolean treatmentCompleted,
        Boolean dispenseCompleted,
        Map<String, Object> sourceSnapshot) {
}
