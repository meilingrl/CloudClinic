package com.neusoft.cloudclinic.registration.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.OutboxEventRepository;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.registration.RegistrationServiceApplication;
import com.neusoft.cloudclinic.registration.domain.QueueTicket;
import com.neusoft.cloudclinic.registration.domain.QueueTicketStatus;
import com.neusoft.cloudclinic.registration.domain.Registration;
import com.neusoft.cloudclinic.registration.domain.RegistrationPaymentStatus;
import com.neusoft.cloudclinic.registration.domain.RegistrationStatus;
import com.neusoft.cloudclinic.registration.repository.QueueTicketRepository;
import com.neusoft.cloudclinic.registration.repository.RegistrationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = RegistrationServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:registration-queue-authorization-integration-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=none"
})
class QueueAuthorizationIntegrationTest {

    @Autowired
    private RegistrationApplicationService service;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private QueueTicketRepository queueTicketRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @BeforeEach
    void clean() {
        outboxEventRepository.deleteAll();
        queueTicketRepository.deleteAll();
        registrationRepository.deleteAll();
    }

    @Test
    void doctorCanAdvanceOwnQueueButNotOtherDoctorQueue() {
        QueueTicket own = saveTicket(21L, 12L, QueueTicketStatus.WAITING);
        QueueTicket other = saveTicket(22L, 12L, QueueTicketStatus.WAITING);

        assertThat(service.call(doctorUser(21L, 12L), own.getId(), "idem-call-own").status()).isEqualTo(QueueTicketStatus.CALLED);
        assertThatThrownBy(() -> service.call(doctorUser(21L, 12L), other.getId(), "idem-call-other"))
                .isInstanceOf(BusinessException.class);

        QueueTicket unchanged = queueTicketRepository.findById(other.getId()).orElseThrow();
        assertThat(unchanged.getStatus()).isEqualTo(QueueTicketStatus.WAITING);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
    }

    @Test
    void sameDepartmentNurseCanAdvanceButCrossDepartmentNurseCannot() {
        QueueTicket sameDepartment = saveTicket(21L, 12L, QueueTicketStatus.CALLED);
        QueueTicket otherDepartment = saveTicket(23L, 13L, QueueTicketStatus.CALLED);

        assertThat(service.skip(nurseUser(12L), sameDepartment.getId(), "idem-skip-same").status()).isEqualTo(QueueTicketStatus.SKIPPED);
        assertThatThrownBy(() -> service.skip(nurseUser(12L), otherDepartment.getId(), "idem-skip-other"))
                .isInstanceOf(BusinessException.class);

        assertThat(queueTicketRepository.findById(otherDepartment.getId()).orElseThrow().getStatus())
                .isEqualTo(QueueTicketStatus.CALLED);
        assertThat(outboxEventRepository.findAll()).hasSize(1);
    }

    @Test
    void patientCannotListOrAdvanceQueue() {
        QueueTicket ticket = saveTicket(21L, 12L, QueueTicketStatus.CALLED);

        assertThatThrownBy(() -> service.listQueue(patientUser(), 21L, LocalDate.of(2026, 6, 17)))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.accept(patientUser(), ticket.getId(), "idem-accept-patient"))
                .isInstanceOf(BusinessException.class);

        assertThat(queueTicketRepository.findById(ticket.getId()).orElseThrow().getStatus())
                .isEqualTo(QueueTicketStatus.CALLED);
        assertThat(outboxEventRepository.findAll()).isEmpty();
    }

    private QueueTicket saveTicket(Long doctorProfileId, Long departmentId, QueueTicketStatus status) {
        Registration registration = registration(doctorProfileId, departmentId);
        registration = registrationRepository.saveAndFlush(registration);
        QueueTicket ticket = new QueueTicket();
        ticket.setRegistrationId(registration.getId());
        ticket.setPatientId(registration.getPatientId());
        ticket.setDepartmentId(departmentId);
        ticket.setDoctorProfileId(doctorProfileId);
        ticket.setAppointmentDate(LocalDate.of(2026, 6, 17));
        ticket.setQueueNo(Math.toIntExact(doctorProfileId));
        ticket.setStatus(status);
        return queueTicketRepository.saveAndFlush(ticket);
    }

    private Registration registration(Long doctorProfileId, Long departmentId) {
        Registration registration = new Registration();
        registration.setRegistrationNo("REG" + doctorProfileId + departmentId);
        registration.setPatientId(500L + doctorProfileId);
        registration.setScheduleId(2000L + doctorProfileId);
        registration.setDepartmentId(departmentId);
        registration.setDepartmentName("科室" + departmentId);
        registration.setDoctorProfileId(doctorProfileId);
        registration.setDoctorStaffId(1000L + doctorProfileId);
        registration.setDoctorName("医生" + doctorProfileId);
        registration.setDoctorTitle("主治医师");
        registration.setAppointmentDate(LocalDate.of(2026, 6, 17));
        registration.setTimeSlot("上午");
        registration.setRegistrationFee(BigDecimal.valueOf(20));
        registration.setChargeBillId(7000L + doctorProfileId);
        registration.setStatus(RegistrationStatus.WAITING);
        registration.setPaymentStatus(RegistrationPaymentStatus.PAID);
        return registration;
    }

    private CurrentUserInfo doctorUser(Long profileId, Long departmentId) {
        return new CurrentUserInfo(2L, "DOCTOR", Set.of("DOCTOR"), null,
                1000L + profileId, departmentId, profileId, "default", 1L, 1L);
    }

    private CurrentUserInfo nurseUser(Long departmentId) {
        return new CurrentUserInfo(3L, "NURSE", Set.of("NURSE"), null,
                401L, departmentId, null, "default", 1L, 1L);
    }

    private CurrentUserInfo patientUser() {
        return new CurrentUserInfo(4L, "PATIENT", Set.of("PATIENT"), 501L,
                null, null, null, "default", 1L, 1L);
    }
}
