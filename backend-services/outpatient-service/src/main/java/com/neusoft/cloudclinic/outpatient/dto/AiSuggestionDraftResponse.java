package com.neusoft.cloudclinic.outpatient.dto;

import com.neusoft.cloudclinic.outpatient.domain.AiSuggestionStatus;
import com.neusoft.cloudclinic.outpatient.domain.SuggestionType;

public record AiSuggestionDraftResponse(Long id, Long visitCaseId, SuggestionType suggestionType,
        String contentJson, String source, AiSuggestionStatus status, Long version) {
}
