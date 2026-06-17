package com.neusoft.cloudclinic.prescription.repository;

import com.neusoft.cloudclinic.prescription.domain.PrescriptionPaymentReadModel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionPaymentReadModelRepository extends JpaRepository<PrescriptionPaymentReadModel, Long> {
    Optional<PrescriptionPaymentReadModel> findByPrescriptionId(Long prescriptionId);
    Optional<PrescriptionPaymentReadModel> findByChargeBillId(Long chargeBillId);
    Optional<PrescriptionPaymentReadModel> findByPaymentRecordId(Long paymentRecordId);
}
