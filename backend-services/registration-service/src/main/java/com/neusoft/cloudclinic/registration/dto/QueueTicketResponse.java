package com.neusoft.cloudclinic.registration.dto;

import com.neusoft.cloudclinic.registration.domain.QueueTicketStatus;

import java.time.LocalDate;

public record QueueTicketResponse(
        Long id,
        Long registrationId,
        Long patientId,
        Long departmentId,
        Long doctorProfileId,
        LocalDate appointmentDate,
        Integer queueNo,
        QueueTicketStatus status,
        Long version) {
}
