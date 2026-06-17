package com.neusoft.cloudclinic.medicalrecord.repository;

import com.neusoft.cloudclinic.medicalrecord.domain.CaseArchive;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseArchiveRepository extends JpaRepository<CaseArchive, Long> {
    Optional<CaseArchive> findByVisitCaseId(Long visitCaseId);
}
