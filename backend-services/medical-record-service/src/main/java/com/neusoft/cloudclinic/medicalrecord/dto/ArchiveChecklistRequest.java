package com.neusoft.cloudclinic.medicalrecord.dto;

public record ArchiveChecklistRequest(
        boolean paymentCompleted,
        boolean refundInProgress,
        boolean medicalTechResultCompleted,
        boolean treatmentCompleted,
        boolean dispenseCompleted,
        boolean notificationFailed,
        boolean aiDegraded,
        boolean ragMissed) {
}
