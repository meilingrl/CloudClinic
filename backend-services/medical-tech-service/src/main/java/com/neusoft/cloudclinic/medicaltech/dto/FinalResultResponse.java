package com.neusoft.cloudclinic.medicaltech.dto;

import java.time.LocalDateTime;

public record FinalResultResponse(
        Long id,
        Long taskId,
        String resultContent,
        String conclusion,
        Long confirmedByStaffId,
        LocalDateTime confirmedAt,
        Long version) {
}
