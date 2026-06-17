package com.neusoft.cloudclinic.catalog.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "department",
        uniqueConstraints = @UniqueConstraint(name = "uk_department_code", columnNames = "code"),
        indexes = {
                @Index(name = "idx_department_status_sort", columnList = "status, sort_order"),
                @Index(name = "idx_department_type", columnList = "department_type")
        })
public class Department extends BaseEntity {

    @Column(name = "code", length = 32, nullable = false)
    private String code;
    @Column(name = "name", length = 128, nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "department_type", length = 32, nullable = false)
    private DepartmentType departmentType;
    @Column(name = "location", length = 128)
    private String location;
    @Column(name = "triage_enabled")
    private Boolean triageEnabled;
    @Column(name = "triage_keywords", columnDefinition = "TEXT")
    private String triageKeywords;
    @Column(name = "description", length = 512)
    private String description;
    @Column(name = "sort_order")
    private Integer sortOrder;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CatalogStatus status;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public DepartmentType getDepartmentType() { return departmentType; }
    public void setDepartmentType(DepartmentType departmentType) { this.departmentType = departmentType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Boolean getTriageEnabled() { return triageEnabled; }
    public void setTriageEnabled(Boolean triageEnabled) { this.triageEnabled = triageEnabled; }
    public String getTriageKeywords() { return triageKeywords; }
    public void setTriageKeywords(String triageKeywords) { this.triageKeywords = triageKeywords; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public CatalogStatus getStatus() { return status; }
    public void setStatus(CatalogStatus status) { this.status = status; }
}
