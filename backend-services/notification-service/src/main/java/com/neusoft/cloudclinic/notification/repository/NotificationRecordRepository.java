package com.neusoft.cloudclinic.notification.repository;

import com.neusoft.cloudclinic.notification.domain.NotificationRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    Optional<NotificationRecord> findByDeduplicationKey(String deduplicationKey);

    List<NotificationRecord> findByRecipientAccountIdAndIdGreaterThanOrderByIdAsc(
            Long recipientAccountId, Long id, Pageable pageable);

    List<NotificationRecord> findByRecipientAccountIdOrderByIdDesc(Long recipientAccountId, Pageable pageable);
}
