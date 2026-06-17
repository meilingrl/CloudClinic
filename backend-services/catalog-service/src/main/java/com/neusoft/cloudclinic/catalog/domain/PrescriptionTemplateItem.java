package com.neusoft.cloudclinic.catalog.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "prescription_template_item",
        indexes = {
                @Index(name = "idx_template_item_template", columnList = "template_id"),
                @Index(name = "idx_template_item_medicine", columnList = "medicine_id")
        })
public class PrescriptionTemplateItem extends BaseEntity {

    @Column(name = "template_id", nullable = false)
    private Long templateId;
    @Column(name = "medicine_id", nullable = false)
    private Long medicineId;
    @Column(name = "medicine_code", length = 64, nullable = false)
    private String medicineCode;
    @Column(name = "medicine_name", length = 128, nullable = false)
    private String medicineName;
    @Column(name = "specification", length = 128)
    private String specification;
    @Column(name = "dosage_form", length = 64)
    private String dosageForm;
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;
    @Column(name = "quantity", precision = 10, scale = 2)
    private BigDecimal quantity;
    @Column(name = "unit", length = 32)
    private String unit;
    @Column(name = "dosage", length = 64)
    private String dosage;
    @Column(name = "frequency", length = 64)
    private String frequency;
    @Column(name = "usage_method", length = 64)
    private String usageMethod;
    @Column(name = "days")
    private Integer days;
    @Column(name = "sort_order")
    private Integer sortOrder;

    public Long getTemplateId() { return templateId; }
    public void setTemplateId(Long templateId) { this.templateId = templateId; }
    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }
    public String getMedicineCode() { return medicineCode; }
    public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }
    public String getDosageForm() { return dosageForm; }
    public void setDosageForm(String dosageForm) { this.dosageForm = dosageForm; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public String getUsageMethod() { return usageMethod; }
    public void setUsageMethod(String usageMethod) { this.usageMethod = usageMethod; }
    public Integer getDays() { return days; }
    public void setDays(Integer days) { this.days = days; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
