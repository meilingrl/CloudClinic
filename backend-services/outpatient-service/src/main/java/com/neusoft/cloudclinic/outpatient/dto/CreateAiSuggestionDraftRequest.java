package com.neusoft.cloudclinic.outpatient.dto;

import com.neusoft.cloudclinic.outpatient.domain.SuggestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAiSuggestionDraftRequest(@NotNull SuggestionType suggestionType,
        @NotBlank String contentJson, String source) {
}
