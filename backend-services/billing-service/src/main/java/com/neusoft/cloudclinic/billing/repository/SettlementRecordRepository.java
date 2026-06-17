package com.neusoft.cloudclinic.billing.repository;

import com.neusoft.cloudclinic.billing.domain.SettlementRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SettlementRecordRepository extends JpaRepository<SettlementRecord, Long> {

    Optional<SettlementRecord> findBySettlementDate(LocalDate settlementDate);
}
