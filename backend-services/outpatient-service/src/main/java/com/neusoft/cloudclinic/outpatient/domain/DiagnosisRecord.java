package com.neusoft.cloudclinic.outpatient.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "diagnosis_record")
public class DiagnosisRecord extends BaseEntity {
    @Column(name = "visit_case_id", nullable = false)
    private Long visitCaseId;
    @Column(name = "diagnosis_code", length = 64)
    private String diagnosisCode;
    @Column(name = "diagnosis_name", nullable = false, length = 256)
    private String diagnosisName;
    @Column(name = "primary_diagnosis", nullable = false)
    private boolean primaryDiagnosis;
    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;

    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public String getDiagnosisCode() { return diagnosisCode; }
    public void setDiagnosisCode(String diagnosisCode) { this.diagnosisCode = diagnosisCode; }
    public String getDiagnosisName() { return diagnosisName; }
    public void setDiagnosisName(String diagnosisName) { this.diagnosisName = diagnosisName; }
    public boolean isPrimaryDiagnosis() { return primaryDiagnosis; }
    public void setPrimaryDiagnosis(boolean primaryDiagnosis) { this.primaryDiagnosis = primaryDiagnosis; }
    public Long getDoctorStaffId() { return doctorStaffId; }
    public void setDoctorStaffId(Long doctorStaffId) { this.doctorStaffId = doctorStaffId; }
}
