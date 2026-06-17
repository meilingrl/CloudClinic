package com.neusoft.cloudclinic.catalog.dto;

import java.math.BigDecimal;

public record PrescriptionTemplateItemResponse(Long id, Long medicineId, String medicineCode, String medicineName,
        String specification, String dosageForm, BigDecimal unitPrice, BigDecimal quantity, String unit,
        String dosage, String frequency, String usageMethod, Integer days, Integer sortOrder) {
}
