package com.neusoft.cloudclinic.common.repository;

import com.neusoft.cloudclinic.common.domain.DeliveryStatus;
import com.neusoft.cloudclinic.common.domain.OutboxDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OutboxDeliveryRepository extends JpaRepository<OutboxDelivery, Long> {

    List<OutboxDelivery> findByEventId(String eventId);

    Optional<OutboxDelivery> findByEventIdAndSubscriberServiceAndHandlerName(
            String eventId, String subscriberService, String handlerName);

    List<OutboxDelivery> findByDeliveryStatus(DeliveryStatus deliveryStatus);

    List<OutboxDelivery> findByDeliveryStatusAndNextRetryAtBefore(
            DeliveryStatus deliveryStatus, LocalDateTime before);
}
