package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.ScheduleSuggestionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleSuggestionItemRepository extends JpaRepository<ScheduleSuggestionItem, Long> {
    List<ScheduleSuggestionItem> findByDraftIdOrderByScheduleDateAscTimeSlotAscDoctorProfileIdAsc(Long draftId);
}
