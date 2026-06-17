package com.neusoft.cloudclinic.ai.dto;

import com.neusoft.cloudclinic.ai.domain.AiStreamStatus;
import java.util.List;

public record AiStreamSessionResponse(
        Long aiRecordId,
        String aiRecordNo,
        Long streamSessionId,
        String streamSessionNo,
        AiStreamStatus status,
        String sseUrl,
        String streamAccessToken,
        String finalResult,
        List<AiStreamChunkResponse> chunks
) {
}
