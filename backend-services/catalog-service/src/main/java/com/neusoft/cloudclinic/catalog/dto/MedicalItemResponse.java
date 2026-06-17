package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.MedicalItemType;

import java.math.BigDecimal;

public record MedicalItemResponse(Long id, String itemCode, String name, MedicalItemType itemType,
        BigDecimal price, Long executionDepartmentId, String executionDepartmentName, String sampleRequirement,
        String bodyPart, String treatmentInstruction, CatalogStatus status, Long version) {
}
