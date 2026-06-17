package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ScheduleSuggestionResponse(Long id, String draftNo, Long departmentId, String departmentName,
        LocalDate startDate, LocalDate endDate, ScheduleSuggestionStatus status, Long aiRecordId,
        String constraintsJson, Long createdByStaffId, Long appliedByStaffId, LocalDateTime appliedAt,
        List<ScheduleSuggestionItemResponse> items) {
}
