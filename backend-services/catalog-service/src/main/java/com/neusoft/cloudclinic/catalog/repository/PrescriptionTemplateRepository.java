package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.PrescriptionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface PrescriptionTemplateRepository extends JpaRepository<PrescriptionTemplate, Long>, JpaSpecificationExecutor<PrescriptionTemplate> {
    Optional<PrescriptionTemplate> findByTemplateCode(String templateCode);
    boolean existsByTemplateCode(String templateCode);
}
