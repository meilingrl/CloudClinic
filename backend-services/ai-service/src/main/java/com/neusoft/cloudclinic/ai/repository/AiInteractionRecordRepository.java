package com.neusoft.cloudclinic.ai.repository;

import com.neusoft.cloudclinic.ai.domain.AiInteractionRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiInteractionRecordRepository extends JpaRepository<AiInteractionRecord, Long> {

    Optional<AiInteractionRecord> findByRecordNo(String recordNo);
}
