package com.neusoft.cloudclinic.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record AiStreamChunkRequest(
        @NotBlank String content,
        Boolean finalChunk
) {
}
