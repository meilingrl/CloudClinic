package com.neusoft.cloudclinic.auth.repository;

import com.neusoft.cloudclinic.auth.domain.PermissionDefinition;
import com.neusoft.cloudclinic.auth.domain.PermissionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PermissionDefinitionRepository extends JpaRepository<PermissionDefinition, Long> {

    Optional<PermissionDefinition> findByPermissionCode(String permissionCode);

    List<PermissionDefinition> findByPermissionType(PermissionType permissionType);

    List<PermissionDefinition> findByEnabled(Boolean enabled);

    List<PermissionDefinition> findByPermissionCodeIn(Collection<String> permissionCodes);

    boolean existsByPermissionCode(String permissionCode);
}
