package com.neusoft.cloudclinic.pharmacy.repository;

import com.neusoft.cloudclinic.pharmacy.domain.PharmacyReturnRecord;
import com.neusoft.cloudclinic.pharmacy.domain.PharmacyReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PharmacyReturnRecordRepository extends JpaRepository<PharmacyReturnRecord, Long> {
    Optional<PharmacyReturnRecord> findFirstByDispenseOrderIdAndStatus(Long dispenseOrderId,
            PharmacyReturnStatus status);
    List<PharmacyReturnRecord> findByDispenseOrderIdOrderByCreatedAtDesc(Long dispenseOrderId);
}
