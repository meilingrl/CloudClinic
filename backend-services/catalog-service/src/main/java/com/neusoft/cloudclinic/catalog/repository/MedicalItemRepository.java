package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.MedicalItem;
import com.neusoft.cloudclinic.catalog.domain.MedicalItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MedicalItemRepository extends JpaRepository<MedicalItem, Long>, JpaSpecificationExecutor<MedicalItem> {
    Optional<MedicalItem> findByItemCode(String itemCode);
    boolean existsByItemCode(String itemCode);
    List<MedicalItem> findByItemTypeAndStatus(MedicalItemType itemType, CatalogStatus status);
}
