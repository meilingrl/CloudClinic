package com.neusoft.cloudclinic.prescription.repository;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionAiReviewRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionAiReviewRecordRepository extends JpaRepository<PrescriptionAiReviewRecord, Long> {
    List<PrescriptionAiReviewRecord> findByPrescriptionIdOrderByReviewedAtDesc(Long prescriptionId);
}
