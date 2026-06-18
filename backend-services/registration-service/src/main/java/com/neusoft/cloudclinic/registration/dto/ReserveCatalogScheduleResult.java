package com.neusoft.cloudclinic.registration.dto;

public record ReserveCatalogScheduleResult(Boolean reserved, String unavailableReason, CatalogScheduleSnapshot schedule) {
}
