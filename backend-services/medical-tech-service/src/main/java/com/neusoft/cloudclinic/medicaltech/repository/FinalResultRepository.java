package com.neusoft.cloudclinic.medicaltech.repository;

import com.neusoft.cloudclinic.medicaltech.domain.FinalResult;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinalResultRepository extends JpaRepository<FinalResult, Long> {
    Optional<FinalResult> findByTaskId(Long taskId);
}
