package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.PrescriptionTemplateItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionTemplateItemRepository extends JpaRepository<PrescriptionTemplateItem, Long> {
    List<PrescriptionTemplateItem> findByTemplateIdOrderBySortOrderAsc(Long templateId);
}
