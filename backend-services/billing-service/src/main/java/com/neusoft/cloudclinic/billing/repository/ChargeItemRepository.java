package com.neusoft.cloudclinic.billing.repository;

import com.neusoft.cloudclinic.billing.domain.ChargeItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChargeItemRepository extends JpaRepository<ChargeItem, Long> {

    List<ChargeItem> findByChargeBillId(Long chargeBillId);
}
