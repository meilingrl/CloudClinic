package com.neusoft.cloudclinic.common.repository;

import com.neusoft.cloudclinic.common.domain.IdempotencyRecord;
import com.neusoft.cloudclinic.common.domain.IdempotencyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

    Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    List<IdempotencyRecord> findByStatusAndExpiresAtBefore(
            IdempotencyStatus status, LocalDateTime before);
}
