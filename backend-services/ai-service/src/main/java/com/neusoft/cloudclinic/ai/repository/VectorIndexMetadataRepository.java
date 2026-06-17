package com.neusoft.cloudclinic.ai.repository;

import com.neusoft.cloudclinic.ai.domain.VectorIndexMetadata;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VectorIndexMetadataRepository extends JpaRepository<VectorIndexMetadata, Long> {

    Optional<VectorIndexMetadata> findByIndexVersion(String indexVersion);

    Optional<VectorIndexMetadata> findFirstByActiveTrueAndEnabledTrueOrderByIdDesc();
}
