package com.neusoft.cloudclinic.ai.repository;

import com.neusoft.cloudclinic.ai.domain.EmbeddingJob;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmbeddingJobRepository extends JpaRepository<EmbeddingJob, Long> {

    Optional<EmbeddingJob> findByJobNo(String jobNo);
}
