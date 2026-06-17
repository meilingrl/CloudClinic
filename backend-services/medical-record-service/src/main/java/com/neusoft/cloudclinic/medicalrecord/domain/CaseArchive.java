package com.neusoft.cloudclinic.medicalrecord.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "case_archive")
public class CaseArchive extends BaseEntity {
    @Column(name = "archive_no", nullable = false, length = 32)
    private String archiveNo;
    @Column(name = "visit_case_id", nullable = false)
    private Long visitCaseId;
    @Column(name = "medical_record_id")
    private Long medicalRecordId;
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    @Column(name = "doctor_staff_id")
    private Long doctorStaffId;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private CaseArchiveStatus status;
    @Column(name = "blocking_json")
    private String blockingJson;
    @Column(name = "warning_json")
    private String warningJson;
    @Column(name = "archived_by_staff_id")
    private Long archivedByStaffId;
    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    public String getArchiveNo() { return archiveNo; }
    public void setArchiveNo(String archiveNo) { this.archiveNo = archiveNo; }
    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public Long getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Long medicalRecordId) { this.medicalRecordId = medicalRecordId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDoctorStaffId() { return doctorStaffId; }
    public void setDoctorStaffId(Long doctorStaffId) { this.doctorStaffId = doctorStaffId; }
    public CaseArchiveStatus getStatus() { return status; }
    public void setStatus(CaseArchiveStatus status) { this.status = status; }
    public String getBlockingJson() { return blockingJson; }
    public void setBlockingJson(String blockingJson) { this.blockingJson = blockingJson; }
    public String getWarningJson() { return warningJson; }
    public void setWarningJson(String warningJson) { this.warningJson = warningJson; }
    public Long getArchivedByStaffId() { return archivedByStaffId; }
    public void setArchivedByStaffId(Long archivedByStaffId) { this.archivedByStaffId = archivedByStaffId; }
    public LocalDateTime getArchivedAt() { return archivedAt; }
    public void setArchivedAt(LocalDateTime archivedAt) { this.archivedAt = archivedAt; }
}
