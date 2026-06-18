package com.neusoft.cloudclinic.registration.dto;

public record ReserveCatalogScheduleCommand(Long patientId, Long registrationId, String tenant) {
}
