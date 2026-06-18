package com.neusoft.cloudclinic.outpatient.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.outpatient.OutpatientServiceApplication;
import com.neusoft.cloudclinic.outpatient.domain.MedicalOrderType;
import com.neusoft.cloudclinic.outpatient.domain.VisitCase;
import com.neusoft.cloudclinic.outpatient.domain.VisitCaseStatus;
import com.neusoft.cloudclinic.outpatient.dto.ConfirmMedicalOrderRequest;
import com.neusoft.cloudclinic.outpatient.dto.SaveInitialConsultationRequest;
import com.neusoft.cloudclinic.outpatient.repository.InitialConsultationRecordRepository;
import com.neusoft.cloudclinic.outpatient.repository.MedicalOrderRepository;
import com.neusoft.cloudclinic.outpatient.repository.VisitCaseRepository;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = OutpatientServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:outpatient-authorization-integration-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class OutpatientAuthorizationIntegrationTest {

    @Autowired
    private OutpatientApplicationService service;

    @Autowired
    private VisitCaseRepository visitCaseRepository;

    @Autowired
    private InitialConsultationRecordRepository initialRepository;

    @Autowired
    private MedicalOrderRepository medicalOrderRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @BeforeEach
    void clean() {
        outboxEventRepository.deleteAll();
        medicalOrderRepository.deleteAll();
        initialRepository.deleteAll();
        visitCaseRepository.deleteAll();
    }

    @Test
    void patientCanReadOnlyOwnedVisitCase() {
        VisitCase own = visitCase(501L, 21L, 12L);
        VisitCase other = visitCase(999L, 21L, 12L);
        visitCaseRepository.saveAndFlush(own);
        visitCaseRepository.saveAndFlush(other);

        assertThat(service.getVisitCase(patientUser(501L), own.getId()).patientId()).isEqualTo(501L);
        assertThatThrownBy(() -> service.getVisitCase(patientUser(501L), other.getId()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void doctorWritesOnlyAssignedVisitCaseAndUnauthorizedWriteDoesNotPersist() {
        VisitCase assigned = visitCase(501L, 21L, 12L);
        VisitCase otherDoctor = visitCase(502L, 22L, 12L);
        visitCaseRepository.saveAndFlush(assigned);
        visitCaseRepository.saveAndFlush(otherDoctor);

        var initial = service.saveInitial(doctorUser(21L, 12L), assigned.getId(),
                new SaveInitialConsultationRequest("头痛", "三天", "正常"));

        assertThat(initial.visitCaseId()).isEqualTo(assigned.getId());
        assertThat(initialRepository.findByVisitCaseId(assigned.getId())).isPresent();
        assertThatThrownBy(() -> service.confirmMedicalOrder(doctorUser(21L, 12L), otherDoctor.getId(),
                new ConfirmMedicalOrderRequest(MedicalOrderType.EXAMINATION, 6001L, "胸部CT", 1, "必要时复查"),
                "idem-order-auth"))
                .isInstanceOf(BusinessException.class);
        assertThat(medicalOrderRepository.findByVisitCaseIdOrderByIdAsc(otherDoctor.getId())).isEmpty();
        assertThat(outboxEventRepository.findAll()).isEmpty();
    }

    @Test
    void nurseReadsSameDepartmentButCannotWriteClinicalFacts() {
        VisitCase visitCase = visitCase(501L, 21L, 12L);
        visitCaseRepository.saveAndFlush(visitCase);

        assertThat(service.getVisitCase(nurseUser(12L), visitCase.getId()).id()).isEqualTo(visitCase.getId());
        assertThatThrownBy(() -> service.saveInitial(nurseUser(12L), visitCase.getId(),
                new SaveInitialConsultationRequest("头痛", "三天", "正常")))
                .isInstanceOf(BusinessException.class);
        assertThat(initialRepository.findByVisitCaseId(visitCase.getId())).isEmpty();
    }

    private VisitCase visitCase(Long patientId, Long doctorProfileId, Long departmentId) {
        VisitCase visitCase = new VisitCase();
        visitCase.setVisitNo("VIS" + patientId + doctorProfileId);
        visitCase.setRegistrationId(patientId + doctorProfileId);
        visitCase.setPatientId(patientId);
        visitCase.setDepartmentId(departmentId);
        visitCase.setDepartmentName("全科门诊");
        visitCase.setDoctorProfileId(doctorProfileId);
        visitCase.setDoctorStaffId(doctorProfileId + 1000L);
        visitCase.setDoctorName("医生" + doctorProfileId);
        visitCase.setAppointmentDate(LocalDate.of(2026, 6, 17));
        visitCase.setChargeBillId(patientId + 2000L);
        visitCase.setStatus(VisitCaseStatus.WAITING);
        return visitCase;
    }

    private CurrentUserInfo patientUser(Long patientId) {
        return new CurrentUserInfo(1L, "PATIENT", Set.of("PATIENT"), patientId,
                null, null, null, "default", 1L, 1L);
    }

    private CurrentUserInfo doctorUser(Long profileId, Long departmentId) {
        return new CurrentUserInfo(2L, "DOCTOR", Set.of("DOCTOR"), null,
                profileId + 1000L, departmentId, profileId, "default", 1L, 1L);
    }

    private CurrentUserInfo nurseUser(Long departmentId) {
        return new CurrentUserInfo(3L, "NURSE", Set.of("NURSE"), null,
                401L, departmentId, null, "default", 1L, 1L);
    }
}
