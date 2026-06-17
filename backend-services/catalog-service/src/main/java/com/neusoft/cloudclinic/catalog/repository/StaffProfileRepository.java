package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.StaffProfile;
import com.neusoft.cloudclinic.catalog.domain.StaffRole;
import com.neusoft.cloudclinic.catalog.domain.StaffStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long>, JpaSpecificationExecutor<StaffProfile> {
    Optional<StaffProfile> findByStaffNo(String staffNo);
    Optional<StaffProfile> findByAuthAccountId(Long authAccountId);
    boolean existsByStaffNo(String staffNo);
    boolean existsByAuthAccountIdAndIdNot(Long authAccountId, Long id);
    List<StaffProfile> findByStaffRoleAndStatus(StaffRole staffRole, StaffStatus status);
}
