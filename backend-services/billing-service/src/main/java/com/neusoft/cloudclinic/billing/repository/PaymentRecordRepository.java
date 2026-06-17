package com.neusoft.cloudclinic.billing.repository;

import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    Optional<PaymentRecord> findFirstByChargeBillIdOrderByPaidAtDesc(Long chargeBillId);

    List<PaymentRecord> findByPaidAtBetween(LocalDateTime start, LocalDateTime end);
}
