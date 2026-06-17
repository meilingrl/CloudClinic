package com.neusoft.cloudclinic.auth.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "role_permission_binding", indexes = {
        @Index(name = "uk_role_permission_binding", columnList = "role_code, permission_code", unique = true),
        @Index(name = "idx_role_permission_binding_permission_code", columnList = "permission_code")
})
public class RolePermissionBinding extends BaseEntity {

    @Column(name = "role_code", nullable = false, length = 64)
    private String roleCode;

    @Column(name = "permission_code", nullable = false, length = 128)
    private String permissionCode;

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }
}
