package com.neusoft.cloudclinic.catalog.dto;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.DepartmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DepartmentRequest {
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    @NotNull
    private DepartmentType departmentType;
    private String location;
    private Boolean triageEnabled;
    private String triageKeywords;
    private String description;
    private Integer sortOrder = 0;
    private CatalogStatus status = CatalogStatus.ENABLED;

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
