package com.neusoft.cloudclinic.common.repository;

import com.neusoft.cloudclinic.common.domain.OperationAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationAuditRepository extends JpaRepository<OperationAudit, Long> {

    List<OperationAudit> findByBusinessTypeAndBusinessId(String businessType, String businessId);

    Page<OperationAudit> findByOperatorId(String operatorId, Pageable pageable);
}
