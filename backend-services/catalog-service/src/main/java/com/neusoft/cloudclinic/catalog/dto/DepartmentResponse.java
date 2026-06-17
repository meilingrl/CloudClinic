package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.DepartmentType;

public record DepartmentResponse(Long id, String code, String name, DepartmentType departmentType,
        String location, Boolean triageEnabled, String triageKeywords, String description,
        Integer sortOrder, CatalogStatus status, Long version) {
}
