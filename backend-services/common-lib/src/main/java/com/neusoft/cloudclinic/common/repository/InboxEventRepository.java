package com.neusoft.cloudclinic.common.repository;

import com.neusoft.cloudclinic.common.domain.InboxEvent;
import com.neusoft.cloudclinic.common.domain.InboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InboxEventRepository extends JpaRepository<InboxEvent, Long> {

    Optional<InboxEvent> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    List<InboxEvent> findByStatus(InboxStatus status);

    List<InboxEvent> findByStatusAndRetryCountLessThan(InboxStatus status, int maxRetryCount);
}
