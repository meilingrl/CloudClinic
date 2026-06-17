package com.neusoft.cloudclinic.auth.repository;

import com.neusoft.cloudclinic.auth.domain.RoleDefinition;
import com.neusoft.cloudclinic.auth.domain.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleDefinitionRepository extends JpaRepository<RoleDefinition, Long> {

    Optional<RoleDefinition> findByRoleCode(String roleCode);

    List<RoleDefinition> findByEnabled(Boolean enabled);

    List<RoleDefinition> findByRoleType(RoleType roleType);

    List<RoleDefinition> findByRoleCodeIn(Collection<String> roleCodes);

    boolean existsByRoleCode(String roleCode);
}
