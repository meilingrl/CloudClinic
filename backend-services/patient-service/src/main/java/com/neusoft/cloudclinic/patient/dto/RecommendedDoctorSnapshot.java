package com.neusoft.cloudclinic.patient.dto;

import java.math.BigDecimal;

public record RecommendedDoctorSnapshot(Long doctorProfileId, Long staffId, String doctorName, String title,
        String specialty, BigDecimal registrationFee, Boolean canRegister) {
}
