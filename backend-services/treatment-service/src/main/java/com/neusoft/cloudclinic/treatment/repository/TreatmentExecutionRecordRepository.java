package com.neusoft.cloudclinic.treatment.repository;

import com.neusoft.cloudclinic.treatment.domain.TreatmentExecutionRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentExecutionRecordRepository extends JpaRepository<TreatmentExecutionRecord, Long> {
    Optional<TreatmentExecutionRecord> findByTaskId(Long taskId);
    List<TreatmentExecutionRecord> findByTaskIdOrderByRecordedAtDesc(Long taskId);
}
