package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.TemplateScope;

import java.util.List;

public record PrescriptionTemplateDetailResponse(Long id, String templateCode, String name, TemplateScope scope,
        Long departmentId, Long doctorProfileId, String description, CatalogStatus status, Long version,
        List<PrescriptionTemplateItemResponse> items) {
}
