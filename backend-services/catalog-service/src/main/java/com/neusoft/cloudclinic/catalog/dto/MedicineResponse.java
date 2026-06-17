package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;

import java.math.BigDecimal;

public record MedicineResponse(Long id, String medicineCode, String genericName, String tradeName,
        String specification, String dosageForm, String unit, BigDecimal price, String stockUnit,
        CatalogStatus status, Long version) {
}
