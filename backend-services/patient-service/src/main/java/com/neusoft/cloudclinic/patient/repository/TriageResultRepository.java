package com.neusoft.cloudclinic.patient.repository;

import com.neusoft.cloudclinic.patient.domain.TriageResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TriageResultRepository extends JpaRepository<TriageResult, Long> {
    Optional<TriageResult> findFirstBySessionIdOrderByCreatedAtDesc(Long sessionId);
}
