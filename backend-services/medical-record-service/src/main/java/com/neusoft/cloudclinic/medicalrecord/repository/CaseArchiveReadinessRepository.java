package com.neusoft.cloudclinic.medicalrecord.repository;

import com.neusoft.cloudclinic.medicalrecord.domain.CaseArchiveReadiness;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseArchiveReadinessRepository extends JpaRepository<CaseArchiveReadiness, Long> {
    Optional<CaseArchiveReadiness> findByVisitCaseId(Long visitCaseId);
}
