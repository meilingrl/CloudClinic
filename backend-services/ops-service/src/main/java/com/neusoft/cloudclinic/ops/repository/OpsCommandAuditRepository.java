package com.neusoft.cloudclinic.ops.repository;

import com.neusoft.cloudclinic.ops.domain.OpsCommandAudit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpsCommandAuditRepository extends JpaRepository<OpsCommandAudit, Long> {

    List<OpsCommandAudit> findByServiceNameAndAction(String serviceName, String action);
}
