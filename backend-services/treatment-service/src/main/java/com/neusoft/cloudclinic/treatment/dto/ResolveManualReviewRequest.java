package com.neusoft.cloudclinic.treatment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResolveManualReviewRequest(@NotBlank String resolution, @NotBlank String reason,
        String financialReference, @NotNull Boolean allowArchive) {
}
