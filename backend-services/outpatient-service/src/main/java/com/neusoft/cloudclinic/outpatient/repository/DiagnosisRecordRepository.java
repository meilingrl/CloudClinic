package com.neusoft.cloudclinic.outpatient.repository;

import com.neusoft.cloudclinic.outpatient.domain.DiagnosisRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisRecordRepository extends JpaRepository<DiagnosisRecord, Long> {
    List<DiagnosisRecord> findByVisitCaseIdOrderByIdAsc(Long visitCaseId);
}
