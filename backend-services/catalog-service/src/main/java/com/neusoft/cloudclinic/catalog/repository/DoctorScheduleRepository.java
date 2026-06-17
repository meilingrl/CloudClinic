package com.neusoft.cloudclinic.catalog.repository;

import com.neusoft.cloudclinic.catalog.domain.DoctorSchedule;
import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.ScheduleTimeSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long>, JpaSpecificationExecutor<DoctorSchedule> {
    boolean existsByDoctorProfileIdAndDepartmentIdAndScheduleDateAndTimeSlot(Long doctorProfileId, Long departmentId,
            LocalDate scheduleDate, ScheduleTimeSlot timeSlot);
    List<DoctorSchedule> findByDepartmentIdAndScheduleDateBetweenAndStatus(Long departmentId,
            LocalDate startDate, LocalDate endDate, ScheduleStatus status);
    List<DoctorSchedule> findByDoctorProfileIdAndScheduleDateBetween(Long doctorProfileId,
            LocalDate startDate, LocalDate endDate);
    @Lock(LockModeType.OPTIMISTIC)
    Optional<DoctorSchedule> findWithLockById(Long id);
}
