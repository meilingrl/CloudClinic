package com.neusoft.cloudclinic.notification.repository;

import com.neusoft.cloudclinic.notification.domain.NotificationCursor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationCursorRepository extends JpaRepository<NotificationCursor, Long> {

    Optional<NotificationCursor> findByAccountId(Long accountId);
}
