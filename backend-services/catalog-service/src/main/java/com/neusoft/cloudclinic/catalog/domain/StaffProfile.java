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
@Table(name = "staff_profile",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_staff_profile_staff_no", columnNames = "staff_no"),
                @UniqueConstraint(name = "uk_staff_profile_auth_account", columnNames = "auth_account_id")
        },
        indexes = {
                @Index(name = "idx_staff_profile_department", columnList = "department_id"),
                @Index(name = "idx_staff_profile_role_status", columnList = "staff_role, status"),
                @Index(name = "idx_staff_profile_auth_account", columnList = "auth_account_id")
        })
public class StaffProfile extends BaseEntity {

    @Column(name = "staff_no", length = 64, nullable = false)
    private String staffNo;
    @Column(name = "name", length = 128, nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "staff_role", length = 32, nullable = false)
    private StaffRole staffRole;
    @Column(name = "department_id", nullable = false)
    private Long departmentId;
    @Column(name = "department_name", length = 128)
    private String departmentName;
    @Column(name = "title", length = 64)
    private String title;
    @Column(name = "phone", length = 32)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private StaffStatus status;
    @Column(name = "auth_account_id")
    private Long authAccountId;
    @Enumerated(EnumType.STRING)
    @Column(name = "account_binding_status", length = 32, nullable = false)
    private AccountBindingStatus accountBindingStatus;
    @Column(name = "binding_failure_reason", length = 512)
    private String bindingFailureReason;
    @Column(name = "tenant", length = 64)
    private String tenant;

    public String getStaffNo() { return staffNo; }
    public void setStaffNo(String staffNo) { this.staffNo = staffNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public StaffRole getStaffRole() { return staffRole; }
    public void setStaffRole(StaffRole staffRole) { this.staffRole = staffRole; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public StaffStatus getStatus() { return status; }
    public void setStatus(StaffStatus status) { this.status = status; }
    public Long getAuthAccountId() { return authAccountId; }
    public void setAuthAccountId(Long authAccountId) { this.authAccountId = authAccountId; }
    public AccountBindingStatus getAccountBindingStatus() { return accountBindingStatus; }
    public void setAccountBindingStatus(AccountBindingStatus accountBindingStatus) { this.accountBindingStatus = accountBindingStatus; }
    public String getBindingFailureReason() { return bindingFailureReason; }
    public void setBindingFailureReason(String bindingFailureReason) { this.bindingFailureReason = bindingFailureReason; }
    public String getTenant() { return tenant; }
    public void setTenant(String tenant) { this.tenant = tenant; }
}
