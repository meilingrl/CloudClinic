package com.neusoft.cloudclinic.medicaltech.repository;

import com.neusoft.cloudclinic.medicaltech.domain.AiPreliminaryReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiPreliminaryReportRepository extends JpaRepository<AiPreliminaryReport, Long> {
    List<AiPreliminaryReport> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}
