package com.neusoft.cloudclinic.ai.dto;

public record AiStreamChunkResponse(
        Integer sequenceNo,
        String content,
        boolean finalChunk
) {
}
