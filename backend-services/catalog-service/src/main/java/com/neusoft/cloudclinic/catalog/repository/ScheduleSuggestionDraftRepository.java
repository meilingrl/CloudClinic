package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionDraft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleSuggestionDraftRepository extends JpaRepository<ScheduleSuggestionDraft, Long> {
    List<ScheduleSuggestionDraft> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);
}
