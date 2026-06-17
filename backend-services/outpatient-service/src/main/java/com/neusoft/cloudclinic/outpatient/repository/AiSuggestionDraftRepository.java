package com.neusoft.cloudclinic.outpatient.repository;

import com.neusoft.cloudclinic.outpatient.domain.AiSuggestionDraft;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiSuggestionDraftRepository extends JpaRepository<AiSuggestionDraft, Long> {
    List<AiSuggestionDraft> findByVisitCaseIdOrderByIdDesc(Long visitCaseId);
}
