package com.neusoft.cloudclinic.auth.repository;

import com.neusoft.cloudclinic.auth.domain.RolePermissionBinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

public interface RolePermissionBindingRepository extends JpaRepository<RolePermissionBinding, Long> {

    List<RolePermissionBinding> findByRoleCode(String roleCode);

    List<RolePermissionBinding> findByRoleCodeIn(Collection<String> roleCodes);

    List<RolePermissionBinding> findByPermissionCode(String permissionCode);

    @Modifying
    @Transactional
    void deleteByRoleCode(String roleCode);
}
