package com.neusoft.cloudclinic.catalog.application;

import com.neusoft.cloudclinic.catalog.domain.DoctorProfile;
import com.neusoft.cloudclinic.catalog.domain.DoctorSchedule;
import com.neusoft.cloudclinic.catalog.domain.ScheduleStatus;
import com.neusoft.cloudclinic.catalog.domain.StaffProfile;
import com.neusoft.cloudclinic.catalog.domain.StaffStatus;
import com.neusoft.cloudclinic.catalog.dto.DoctorCompatListResponse;
import com.neusoft.cloudclinic.catalog.dto.DoctorDetailResponse;
import com.neusoft.cloudclinic.catalog.dto.DoctorSummaryResponse;
import com.neusoft.cloudclinic.catalog.dto.ScheduleSnapshotResponse;
import com.neusoft.cloudclinic.catalog.repository.DoctorProfileRepository;
import com.neusoft.cloudclinic.catalog.repository.DoctorScheduleRepository;
import com.neusoft.cloudclinic.catalog.repository.StaffProfileRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DoctorQueryService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final DoctorScheduleRepository scheduleRepository;

    public DoctorQueryService(DoctorProfileRepository doctorProfileRepository,
            StaffProfileRepository staffProfileRepository,
            DoctorScheduleRepository scheduleRepository) {
        this.doctorProfileRepository = doctorProfileRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public List<DoctorSummaryResponse> listDoctors(Long departmentId, Boolean canRegister,
            LocalDate startDate, LocalDate endDate) {
        return doctorProfileRepository.findAll().stream()
                .map(doctor -> {
                    StaffProfile staff = staffProfileRepository.findById(doctor.getStaffId()).orElse(null);
                    if (staff == null || (departmentId != null && !departmentId.equals(staff.getDepartmentId()))) {
                        return null;
                    }
                    if (Boolean.TRUE.equals(canRegister)
                            && (!Boolean.TRUE.equals(doctor.getCanRegister()) || staff.getStatus() != StaffStatus.ACTIVE)) {
                        return null;
                    }
                    return CatalogMappingSupport.toDoctorSummary(doctor, staff, schedules(doctor.getId(), startDate, endDate));
                })
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    public DoctorDetailResponse getDoctor(Long doctorProfileId) {
        DoctorProfile doctor = doctorProfileRepository.findById(doctorProfileId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        StaffProfile staff = staffProfileRepository.findById(doctor.getStaffId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        return CatalogMappingSupport.toDoctorDetail(doctor, staff, schedules(doctor.getId(), null, null));
    }

    public DoctorDetailResponse getDoctorByStaffId(Long staffId) {
        DoctorProfile doctor = doctorProfileRepository.findByStaffId(staffId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        return getDoctor(doctor.getId());
    }

    public List<DoctorCompatListResponse> listDoctorCompat(Long departmentId, LocalDate date) {
        return listDoctors(departmentId, true, date, date).stream()
                .map(doctor -> new DoctorCompatListResponse(doctor.doctorProfileId(), doctor.doctorName(),
                        doctor.departmentId(), doctor.departmentName(), doctor.title(), doctor.specialty(),
                        doctor.registrationFee(), doctor.canRegister(), doctor.availableSchedules()))
                .toList();
    }

    public DoctorDetailResponse getDoctorCompat(Long doctorId) {
        try {
            return getDoctor(doctorId);
        } catch (BusinessException e) {
            return getDoctorByStaffId(doctorId);
        }
    }

    private List<ScheduleSnapshotResponse> schedules(Long doctorProfileId, LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate == null ? LocalDate.now() : startDate;
        LocalDate end = endDate == null ? start.plusDays(31) : endDate;
        return scheduleRepository.findByDoctorProfileIdAndScheduleDateBetween(doctorProfileId, start, end).stream()
                .filter(schedule -> schedule.getStatus() == ScheduleStatus.OPEN)
                .filter(schedule -> schedule.getRemainingQuota() != null && schedule.getRemainingQuota() > 0)
                .map(CatalogMappingSupport::toScheduleResponse)
                .toList();
    }
}
