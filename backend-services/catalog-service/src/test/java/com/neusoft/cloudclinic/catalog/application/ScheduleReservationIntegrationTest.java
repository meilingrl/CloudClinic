package com.neusoft.cloudclinic.catalog.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.catalog.CatalogServiceApplication;
import com.neusoft.cloudclinic.catalog.domain.AccountBindingStatus;
import com.neusoft.cloudclinic.catalog.domain.CatalogStatus;
import com.neusoft.cloudclinic.catalog.domain.Department;
import com.neusoft.cloudclinic.catalog.domain.DepartmentType;
import com.neusoft.cloudclinic.catalog.domain.DoctorProfile;
import com.neusoft.cloudclinic.catalog.domain.DoctorSchedule;
import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleTimeSlot;
import com.neusoft.cloudclinic.catalog.domain.StaffProfile;
import com.neusoft.cloudclinic.catalog.domain.StaffRole;
import com.neusoft.cloudclinic.catalog.domain.StaffStatus;
import com.neusoft.cloudclinic.catalog.dto.ReservePreviewRequest;
import com.neusoft.cloudclinic.catalog.repository.DepartmentRepository;
import com.neusoft.cloudclinic.catalog.repository.DoctorProfileRepository;
import com.neusoft.cloudclinic.catalog.repository.DoctorScheduleRepository;
import com.neusoft.cloudclinic.catalog.repository.StaffProfileRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = CatalogServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog-schedule-reservation-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ScheduleReservationIntegrationTest {

    @Autowired
    private ScheduleApplicationService service;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private StaffProfileRepository staffProfileRepository;
    @Autowired
    private DoctorProfileRepository doctorProfileRepository;
    @Autowired
    private DoctorScheduleRepository scheduleRepository;

    @BeforeEach
    void clean() {
        scheduleRepository.deleteAll();
        doctorProfileRepository.deleteAll();
        staffProfileRepository.deleteAll();
        departmentRepository.deleteAll();
    }

    @Test
    void reserveUsesRealJpaScheduleFactsAndReducesRemainingQuota() {
        Department department = departmentRepository.saveAndFlush(department());
        StaffProfile staff = staffProfileRepository.saveAndFlush(staff(department));
        DoctorProfile doctor = doctorProfileRepository.saveAndFlush(doctor(staff));
        DoctorSchedule schedule = scheduleRepository.saveAndFlush(schedule(department, staff, doctor));

        var response = service.reserve(schedule.getId(), request());

        assertThat(response.reserved()).isTrue();
        assertThat(response.schedule().scheduleId()).isEqualTo(schedule.getId());
        assertThat(response.schedule().doctorProfileId()).isEqualTo(doctor.getId());
        assertThat(response.schedule().staffId()).isEqualTo(staff.getId());
        assertThat(response.schedule().doctorName()).isEqualTo("真实医生");
        assertThat(response.schedule().departmentId()).isEqualTo(department.getId());
        assertThat(response.schedule().departmentName()).isEqualTo("真实内科");
        assertThat(response.schedule().remainingQuota()).isEqualTo(1);
        assertThat(scheduleRepository.findById(schedule.getId()).orElseThrow().getRemainingQuota()).isEqualTo(1);
    }

    @Test
    void reserveRejectsExhaustedScheduleWithoutChangingQuota() {
        Department department = departmentRepository.saveAndFlush(department());
        StaffProfile staff = staffProfileRepository.saveAndFlush(staff(department));
        DoctorProfile doctor = doctorProfileRepository.saveAndFlush(doctor(staff));
        DoctorSchedule schedule = schedule(department, staff, doctor);
        schedule.setRemainingQuota(0);
        schedule = scheduleRepository.saveAndFlush(schedule);

        var response = service.reserve(schedule.getId(), request());

        assertThat(response.reserved()).isFalse();
        assertThat(response.unavailableReason()).isEqualTo("剩余号源不足");
        assertThat(scheduleRepository.findById(schedule.getId()).orElseThrow().getRemainingQuota()).isZero();
    }

    private ReservePreviewRequest request() {
        ReservePreviewRequest request = new ReservePreviewRequest();
        request.setPatientId(501L);
        request.setTenant("default");
        return request;
    }

    private Department department() {
        Department department = new Department();
        department.setCode("DEPT-REAL");
        department.setName("真实内科");
        department.setDepartmentType(DepartmentType.CLINICAL);
        department.setStatus(CatalogStatus.ENABLED);
        return department;
    }

    private StaffProfile staff(Department department) {
        StaffProfile staff = new StaffProfile();
        staff.setStaffNo("DOC-REAL");
        staff.setName("真实医生");
        staff.setStaffRole(StaffRole.DOCTOR);
        staff.setDepartmentId(department.getId());
        staff.setDepartmentName(department.getName());
        staff.setTitle("主任医师");
        staff.setStatus(StaffStatus.ACTIVE);
        staff.setAccountBindingStatus(AccountBindingStatus.UNBOUND);
        staff.setTenant("default");
        return staff;
    }

    private DoctorProfile doctor(StaffProfile staff) {
        DoctorProfile doctor = new DoctorProfile();
        doctor.setStaffId(staff.getId());
        doctor.setSpecialty("内科");
        doctor.setRegistrationFee(new BigDecimal("35.00"));
        doctor.setCanRegister(true);
        return doctor;
    }

    private DoctorSchedule schedule(Department department, StaffProfile staff, DoctorProfile doctor) {
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctorProfileId(doctor.getId());
        schedule.setStaffId(staff.getId());
        schedule.setDoctorName(staff.getName());
        schedule.setDepartmentId(department.getId());
        schedule.setDepartmentName(department.getName());
        schedule.setScheduleDate(LocalDate.now().plusDays(1));
        schedule.setTimeSlot(ScheduleTimeSlot.MORNING);
        schedule.setTotalQuota(2);
        schedule.setRemainingQuota(2);
        schedule.setRegistrationFee(new BigDecimal("35.00"));
        schedule.setStatus(ScheduleStatus.OPEN);
        schedule.setSource("TEST");
        return schedule;
    }
}
