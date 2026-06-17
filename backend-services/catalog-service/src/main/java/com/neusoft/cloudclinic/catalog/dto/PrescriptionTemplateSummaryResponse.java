package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.TemplateScope;

public record PrescriptionTemplateSummaryResponse(Long id, String templateCode, String name, TemplateScope scope,
        Long departmentId, Long doctorProfileId, CatalogStatus status, Long version) {
}
