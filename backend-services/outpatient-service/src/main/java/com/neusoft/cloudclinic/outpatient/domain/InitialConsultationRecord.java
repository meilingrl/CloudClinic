package com.neusoft.cloudclinic.outpatient.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "initial_consultation_record", uniqueConstraints = {
        @UniqueConstraint(name = "uk_initial_visit", columnNames = "visit_case_id")
})
public class InitialConsultationRecord extends BaseEntity {
    @Column(name = "visit_case_id", nullable = false)
    private Long visitCaseId;
    @Column(name = "chief_complaint", nullable = false, length = 1000)
    private String chiefComplaint;
    @Column(name = "present_illness", length = 2000)
    private String presentIllness;
    @Column(name = "physical_exam", length = 2000)
    private String physicalExam;

    public Long getVisitCaseId() { return visitCaseId; }
    public void setVisitCaseId(Long visitCaseId) { this.visitCaseId = visitCaseId; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public String getPresentIllness() { return presentIllness; }
    public void setPresentIllness(String presentIllness) { this.presentIllness = presentIllness; }
    public String getPhysicalExam() { return physicalExam; }
    public void setPhysicalExam(String physicalExam) { this.physicalExam = physicalExam; }
}
