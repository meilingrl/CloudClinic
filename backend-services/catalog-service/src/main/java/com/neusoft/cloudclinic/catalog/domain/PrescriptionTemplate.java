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
@Table(name = "prescription_template",
        uniqueConstraints = @UniqueConstraint(name = "uk_prescription_template_code", columnNames = "template_code"),
        indexes = {
                @Index(name = "idx_prescription_template_scope", columnList = "scope, department_id, doctor_profile_id"),
                @Index(name = "idx_prescription_template_status", columnList = "status")
        })
public class PrescriptionTemplate extends BaseEntity {

    @Column(name = "template_code", length = 64, nullable = false)
    private String templateCode;
    @Column(name = "name", length = 128, nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "scope", length = 32, nullable = false)
    private TemplateScope scope;
    @Column(name = "department_id")
    private Long departmentId;
    @Column(name = "doctor_profile_id")
    private Long doctorProfileId;
    @Column(name = "description", length = 512)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CatalogStatus status;

    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public TemplateScope getScope() { return scope; }
    public void setScope(TemplateScope scope) { this.scope = scope; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public Long getDoctorProfileId() { return doctorProfileId; }
    public void setDoctorProfileId(Long doctorProfileId) { this.doctorProfileId = doctorProfileId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public CatalogStatus getStatus() { return status; }
    public void setStatus(CatalogStatus status) { this.status = status; }
}
