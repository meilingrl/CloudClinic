package com.neusoft.cloudclinic.pharmacy.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "dispense_item")
public class DispenseItem extends BaseEntity {
    @Column(name = "dispense_order_id", nullable = false)
    private Long dispenseOrderId;
    @Column(name = "drug_id")
    private Long drugId;
    @Column(name = "drug_name", nullable = false, length = 128)
    private String drugName;
    @Column(name = "dosage", length = 128)
    private String dosage;
    @Column(name = "usage_method", length = 128)
    private String usageMethod;
    @Column(name = "frequency", length = 64)
    private String frequency;
    @Column(name = "duration_days")
    private Integer durationDays;
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(name = "remarks", length = 512)
    private String remarks;

    public Long getDispenseOrderId() { return dispenseOrderId; }
    public void setDispenseOrderId(Long dispenseOrderId) { this.dispenseOrderId = dispenseOrderId; }
    public Long getDrugId() { return drugId; }
    public void setDrugId(Long drugId) { this.drugId = drugId; }
    public String getDrugName() { return drugName; }
    public void setDrugName(String drugName) { this.drugName = drugName; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public String getUsageMethod() { return usageMethod; }
    public void setUsageMethod(String usageMethod) { this.usageMethod = usageMethod; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer durationDays) { this.durationDays = durationDays; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
