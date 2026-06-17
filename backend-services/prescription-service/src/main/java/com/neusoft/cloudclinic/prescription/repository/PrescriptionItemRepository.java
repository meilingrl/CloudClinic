package com.neusoft.cloudclinic.prescription.repository;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, Long> {
    List<PrescriptionItem> findByPrescriptionIdOrderByIdAsc(Long prescriptionId);
}
