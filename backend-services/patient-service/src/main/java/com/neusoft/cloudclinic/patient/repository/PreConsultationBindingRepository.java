package com.neusoft.cloudclinic.patient.repository;

import com.neusoft.cloudclinic.patient.domain.PreConsultationBinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreConsultationBindingRepository extends JpaRepository<PreConsultationBinding, Long> {
    Optional<PreConsultationBinding> findByRegistrationId(Long registrationId);
    Optional<PreConsultationBinding> findByVisitCaseId(Long visitCaseId);
}
