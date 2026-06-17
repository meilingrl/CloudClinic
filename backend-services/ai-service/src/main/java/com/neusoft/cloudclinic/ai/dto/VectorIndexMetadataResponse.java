package com.neusoft.cloudclinic.ai.dto;

public record VectorIndexMetadataResponse(
        Long id,
        String indexNo,
        String indexVersion,
        String provider,
        String status,
        int chunkCount,
        boolean active,
        boolean enabled,
        String description
) {
}
