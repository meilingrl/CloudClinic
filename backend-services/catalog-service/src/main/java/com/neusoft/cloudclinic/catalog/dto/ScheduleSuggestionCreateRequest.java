package com.neusoft.cloudclinic.catalog.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ScheduleSuggestionCreateRequest {
    private Long departmentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Long> doctorProfileIds;
    private Map<String, Object> constraints;
    private Boolean stream;

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public List<Long> getDoctorProfileIds() { return doctorProfileIds; }
    public void setDoctorProfileIds(List<Long> doctorProfileIds) { this.doctorProfileIds = doctorProfileIds; }
    public Map<String, Object> getConstraints() { return constraints; }
    public void setConstraints(Map<String, Object> constraints) { this.constraints = constraints; }
    public Boolean getStream() { return stream; }
    public void setStream(Boolean stream) { this.stream = stream; }
}
