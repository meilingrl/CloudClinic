package com.neusoft.cloudclinic.patient.repository;

import com.neusoft.cloudclinic.patient.domain.PreConsultationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PreConsultationMessageRepository extends JpaRepository<PreConsultationMessage, Long> {
    List<PreConsultationMessage> findBySessionIdOrderByTurnNoAsc(Long sessionId);
    int countBySessionId(Long sessionId);
}
