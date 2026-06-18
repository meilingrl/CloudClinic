package com.neusoft.cloudclinic.ops.repository;

import com.neusoft.cloudclinic.ops.domain.OpsTargetHealthSnapshot;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpsTargetHealthSnapshotRepository extends JpaRepository<OpsTargetHealthSnapshot, Long> {

    List<OpsTargetHealthSnapshot> findByServiceName(String serviceName);
}
