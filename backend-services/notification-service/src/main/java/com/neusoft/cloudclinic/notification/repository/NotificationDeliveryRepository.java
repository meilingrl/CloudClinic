package com.neusoft.cloudclinic.notification.repository;

import com.neusoft.cloudclinic.notification.domain.NotificationDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, Long> {
}
