package com.neusoft.cloudclinic.outpatient.dto;

import com.neusoft.cloudclinic.outpatient.domain.VisitCaseStatus;
import java.time.LocalDate;

public record VisitCaseResponse(Long id, String visitNo, Long registrationId, Long patientId,
        Long departmentId, String departmentName, Long doctorProfileId, Long doctorStaffId,
        String doctorName, LocalDate appointmentDate, Long chargeBillId, VisitCaseStatus status,
        Long version) {
}
