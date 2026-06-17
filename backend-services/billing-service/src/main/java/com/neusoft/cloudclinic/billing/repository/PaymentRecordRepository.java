package com.neusoft.cloudclinic.billing.repository;

import com.neusoft.cloudclinic.billing.domain.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
}
