package com.neusoft.cloudclinic.ai.dto;

public record RagChunkHitResponse(
        Long chunkId,
        String chunkNo,
        Long documentId,
        String documentNo,
        String documentTitle,
        String content,
        int score,
        String indexVersion
) {
}
