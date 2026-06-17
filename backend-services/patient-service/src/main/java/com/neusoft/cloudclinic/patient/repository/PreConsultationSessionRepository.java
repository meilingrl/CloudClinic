package com.neusoft.cloudclinic.patient.repository;

import com.neusoft.cloudclinic.patient.domain.PreConsultationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface PreConsultationSessionRepository extends JpaRepository<PreConsultationSession, Long>, JpaSpecificationExecutor<PreConsultationSession> {
    Optional<PreConsultationSession> findFirstByPatientIdOrderByCreatedAtDesc(Long patientId);
    Optional<PreConsultationSession> findByRegistrationId(Long registrationId);
    Optional<PreConsultationSession> findByVisitCaseId(Long visitCaseId);
    List<PreConsultationSession> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
