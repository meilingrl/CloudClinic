package com.neusoft.cloudclinic.outpatient.application;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.outpatient.OutpatientServiceApplication;
import com.neusoft.cloudclinic.outpatient.domain.MedicalOrderType;
import com.neusoft.cloudclinic.outpatient.domain.VisitCase;
import com.neusoft.cloudclinic.outpatient.domain.VisitCaseStatus;
import com.neusoft.cloudclinic.outpatient.dto.ConfirmMedicalOrderRequest;
import com.neusoft.cloudclinic.outpatient.repository.MedicalOrderRepository;
import com.neusoft.cloudclinic.outpatient.repository.VisitCaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = OutpatientServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:outpatient-idempotency-integration-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class OutpatientIdempotencyIntegrationTest {

    @Autowired
    private OutpatientApplicationService service;
    @Autowired
    private VisitCaseRepository visitCaseRepository;
    @Autowired
    private MedicalOrderRepository medicalOrderRepository;
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @BeforeEach
    void clean() {
        idempotencyRecordRepository.deleteAll();
        outboxEventRepository.deleteAll();
        medicalOrderRepository.deleteAll();
        visitCaseRepository.deleteAll();
    }

    @Test
    void confirmMedicalOrderReplaysCompletedResponseWithoutSecondOrderOrOutbox() {
        VisitCase visitCase = visitCase(11L);

        var first = service.confirmMedicalOrder(doctorUser(), visitCase.getId(), request("胸部CT"),
                "order-key-1");
        var replay = service.confirmMedicalOrder(doctorUser(), visitCase.getId(), request("胸部CT"),
                "order-key-1");

        assertThat(replay).isEqualTo(first);
        assertThat(medicalOrderRepository.findAll()).hasSize(1);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
        assertThat(visitCaseRepository.findById(visitCase.getId()).orElseThrow().getStatus())
                .isEqualTo(VisitCaseStatus.ORDER_CONFIRMED);
    }

    @Test
    void confirmMedicalOrderSameKeyDifferentRequestConflicts() {
        VisitCase visitCase = visitCase(12L);
        service.confirmMedicalOrder(doctorUser(), visitCase.getId(), request("胸部CT"), "order-key-2");

        assertThatThrownBy(() -> service.confirmMedicalOrder(doctorUser(), visitCase.getId(), request("血常规"),
                "order-key-2"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.IDEMPOTENCY_REPLAY));

        assertThat(medicalOrderRepository.findAll()).hasSize(1);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
        assertThat(idempotencyRecordRepository.findByIdempotencyKey("order-key-2")).isPresent();
    }

    private VisitCase visitCase(long registrationId) {
        VisitCase visitCase = new VisitCase();
        visitCase.setVisitNo("VISIDEMP" + registrationId);
        visitCase.setRegistrationId(registrationId);
        visitCase.setPatientId(501L);
        visitCase.setDepartmentId(12L);
        visitCase.setDepartmentName("全科门诊");
        visitCase.setDoctorProfileId(21L);
        visitCase.setDoctorStaffId(301L);
        visitCase.setDoctorName("医生A");
        visitCase.setAppointmentDate(LocalDate.of(2026, 6, 17));
        visitCase.setChargeBillId(701L);
        visitCase.setStatus(VisitCaseStatus.WAITING);
        return visitCaseRepository.saveAndFlush(visitCase);
    }

    private ConfirmMedicalOrderRequest request(String itemName) {
        return new ConfirmMedicalOrderRequest(MedicalOrderType.EXAMINATION, 6001L, itemName, 1, "必要时复查");
    }

    private CurrentUserInfo doctorUser() {
        return new CurrentUserInfo(2L, "DOCTOR", Set.of("DOCTOR"), null,
                301L, 12L, 21L, "default", 1L, 1L);
    }
}
