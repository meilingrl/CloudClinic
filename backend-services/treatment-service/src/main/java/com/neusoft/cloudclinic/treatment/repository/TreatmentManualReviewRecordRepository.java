package com.neusoft.cloudclinic.treatment.repository;

import com.neusoft.cloudclinic.treatment.domain.TreatmentManualReviewRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TreatmentManualReviewRecordRepository extends JpaRepository<TreatmentManualReviewRecord, Long> {
    List<TreatmentManualReviewRecord> findByTaskIdOrderByResolvedAtDesc(Long taskId);
}
