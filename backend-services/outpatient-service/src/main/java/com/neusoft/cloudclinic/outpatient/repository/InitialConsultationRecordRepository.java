package com.neusoft.cloudclinic.outpatient.repository;

import com.neusoft.cloudclinic.outpatient.domain.InitialConsultationRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InitialConsultationRecordRepository extends JpaRepository<InitialConsultationRecord, Long> {
    Optional<InitialConsultationRecord> findByVisitCaseId(Long visitCaseId);
}
