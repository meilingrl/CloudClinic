package com.neusoft.cloudclinic.ai.repository;

import com.neusoft.cloudclinic.ai.domain.AiStreamSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiStreamSessionRepository extends JpaRepository<AiStreamSession, Long> {

    Optional<AiStreamSession> findBySessionNo(String sessionNo);
}
