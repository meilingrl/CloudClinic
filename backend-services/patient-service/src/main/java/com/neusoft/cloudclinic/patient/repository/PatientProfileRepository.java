package com.neusoft.cloudclinic.patient.repository;

import com.neusoft.cloudclinic.patient.domain.IdDocumentType;
import com.neusoft.cloudclinic.patient.domain.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long>, JpaSpecificationExecutor<PatientProfile> {
    Optional<PatientProfile> findByPhone(String phone);
    Optional<PatientProfile> findByAuthAccountId(Long authAccountId);
    boolean existsByPhone(String phone);
    boolean existsByIdDocumentTypeAndIdDocumentNo(IdDocumentType idDocumentType, String idDocumentNo);
}
