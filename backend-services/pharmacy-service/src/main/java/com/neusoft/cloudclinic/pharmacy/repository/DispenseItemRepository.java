package com.neusoft.cloudclinic.pharmacy.repository;

import com.neusoft.cloudclinic.pharmacy.domain.DispenseItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispenseItemRepository extends JpaRepository<DispenseItem, Long> {
    List<DispenseItem> findByDispenseOrderIdOrderByIdAsc(Long dispenseOrderId);
}
