package com.neusoft.cloudclinic.medicalrecord.repository;

import com.neusoft.cloudclinic.medicalrecord.domain.MedicalRecordDraft;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalRecordDraftRepository extends JpaRepository<MedicalRecordDraft, Long> {
    Optional<MedicalRecordDraft> findTopByVisitCaseIdOrderByIdDesc(Long visitCaseId);
    List<MedicalRecordDraft> findByVisitCaseIdOrderByIdDesc(Long visitCaseId);
}
