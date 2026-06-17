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
@Table(name = "medical_item",
        uniqueConstraints = @UniqueConstraint(name = "uk_medical_item_code", columnNames = "item_code"),
        indexes = {
                @Index(name = "idx_medical_item_type_status", columnList = "item_type, status"),
                @Index(name = "idx_medical_item_execution_department", columnList = "execution_department_id")
        })
public class MedicalItem extends BaseEntity {

    @Column(name = "item_code", length = 64, nullable = false)
    private String itemCode;
    @Column(name = "name", length = 128, nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", length = 32, nullable = false)
    private MedicalItemType itemType;
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;
    @Column(name = "execution_department_id")
    private Long executionDepartmentId;
    @Column(name = "execution_department_name", length = 128)
    private String executionDepartmentName;
    @Column(name = "sample_requirement", length = 256)
    private String sampleRequirement;
    @Column(name = "body_part", length = 128)
    private String bodyPart;
    @Column(name = "treatment_instruction", length = 512)
    private String treatmentInstruction;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CatalogStatus status;

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public MedicalItemType getItemType() { return itemType; }
    public void setItemType(MedicalItemType itemType) { this.itemType = itemType; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Long getExecutionDepartmentId() { return executionDepartmentId; }
    public void setExecutionDepartmentId(Long executionDepartmentId) { this.executionDepartmentId = executionDepartmentId; }
    public String getExecutionDepartmentName() { return executionDepartmentName; }
    public void setExecutionDepartmentName(String executionDepartmentName) { this.executionDepartmentName = executionDepartmentName; }
    public String getSampleRequirement() { return sampleRequirement; }
    public void setSampleRequirement(String sampleRequirement) { this.sampleRequirement = sampleRequirement; }
    public String getBodyPart() { return bodyPart; }
    public void setBodyPart(String bodyPart) { this.bodyPart = bodyPart; }
    public String getTreatmentInstruction() { return treatmentInstruction; }
    public void setTreatmentInstruction(String treatmentInstruction) { this.treatmentInstruction = treatmentInstruction; }
    public CatalogStatus getStatus() { return status; }
    public void setStatus(CatalogStatus status) { this.status = status; }
}
