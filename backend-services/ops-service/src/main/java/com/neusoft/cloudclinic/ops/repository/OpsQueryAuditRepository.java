package com.neusoft.cloudclinic.ops.repository;

import com.neusoft.cloudclinic.ops.domain.OpsQueryAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpsQueryAuditRepository extends JpaRepository<OpsQueryAudit, Long> {
}
