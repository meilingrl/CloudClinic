package com.neusoft.cloudclinic.registration.repository;

import com.neusoft.cloudclinic.registration.domain.QueueTicket;
import com.neusoft.cloudclinic.registration.domain.QueueTicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface QueueTicketRepository extends JpaRepository<QueueTicket, Long> {

    Optional<QueueTicket> findByRegistrationId(Long registrationId);

    long countByDoctorProfileIdAndAppointmentDate(Long doctorProfileId, LocalDate appointmentDate);

    List<QueueTicket> findByDoctorProfileIdAndAppointmentDateAndStatusOrderByQueueNoAsc(Long doctorProfileId,
            LocalDate appointmentDate, QueueTicketStatus status);

    List<QueueTicket> findByDoctorProfileIdAndAppointmentDateOrderByQueueNoAsc(Long doctorProfileId,
            LocalDate appointmentDate);
}
