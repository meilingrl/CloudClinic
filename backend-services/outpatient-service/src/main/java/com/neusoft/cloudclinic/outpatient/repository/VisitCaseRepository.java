package com.neusoft.cloudclinic.outpatient.repository;

import com.neusoft.cloudclinic.outpatient.domain.VisitCase;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitCaseRepository extends JpaRepository<VisitCase, Long> {
    Optional<VisitCase> findByRegistrationId(Long registrationId);
    List<VisitCase> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<VisitCase> findByDoctorProfileIdOrderByCreatedAtDesc(Long doctorProfileId);
}
