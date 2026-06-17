package com.neusoft.cloudclinic.outpatient.repository;

import com.neusoft.cloudclinic.outpatient.domain.MedicalOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalOrderRepository extends JpaRepository<MedicalOrder, Long> {
    List<MedicalOrder> findByVisitCaseIdOrderByIdAsc(Long visitCaseId);
}
