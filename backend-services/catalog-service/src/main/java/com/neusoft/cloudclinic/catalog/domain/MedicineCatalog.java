package com.neusoft.cloudclinic.catalog.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(name = "medicine_catalog",
        uniqueConstraints = @UniqueConstraint(name = "uk_medicine_catalog_code", columnNames = "medicine_code"),
        indexes = @Index(name = "idx_medicine_catalog_status", columnList = "status"))
public class MedicineCatalog extends BaseEntity {

    @Column(name = "medicine_code", length = 64, nullable = false)
    private String medicineCode;
    @Column(name = "generic_name", length = 128, nullable = false)
    private String genericName;
    @Column(name = "trade_name", length = 128)
    private String tradeName;
    @Column(name = "specification", length = 128)
    private String specification;
    @Column(name = "dosage_form", length = 64)
    private String dosageForm;
    @Column(name = "unit", length = 32)
    private String unit;
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;
    @Column(name = "stock_unit", length = 32)
    private String stockUnit;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CatalogStatus status;

    public String getMedicineCode() { return medicineCode; }
    public void setMedicineCode(String medicineCode) { this.medicineCode = medicineCode; }
    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }
    public String getTradeName() { return tradeName; }
    public void setTradeName(String tradeName) { this.tradeName = tradeName; }
    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }
    public String getDosageForm() { return dosageForm; }
    public void setDosageForm(String dosageForm) { this.dosageForm = dosageForm; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getStockUnit() { return stockUnit; }
    public void setStockUnit(String stockUnit) { this.stockUnit = stockUnit; }
    public CatalogStatus getStatus() { return status; }
    public void setStatus(CatalogStatus status) { this.status = status; }
}
