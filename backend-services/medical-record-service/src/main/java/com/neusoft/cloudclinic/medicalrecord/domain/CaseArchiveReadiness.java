package com.neusoft.cloudclinic.medicalrecord.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "case_archive_readiness")
public class CaseArchiveReadiness extends BaseEntity {

    @Column(name = "visit_case_id", nullable = false)
    private Long visitCaseId;

    @Column(name = "payment_completed")
    private Boolean paymentCompleted;

    @Column(name = "refund_in_progress")
    private Boolean refundInProgress;

    @Column(name = "medical_tech_result_completed")
    private Boolean medicalTechResultCompleted;

    @Column(name = "treatment_completed")
    private Boolean treatmentCompleted;

    @Column(name = "dispense_completed")
    private Boolean dispenseCompleted;

    @Column(name = "source_snapshot", columnDefinition = "TEXT")
    private String sourceSnapshot;

    @Column(name = "last_fact_at")
    private LocalDateTime lastFactAt;

    public Long getVisitCaseId() {
        return visitCaseId;
    }

    public void setVisitCaseId(Long visitCaseId) {
        this.visitCaseId = visitCaseId;
    }

    public Boolean getPaymentCompleted() {
        return paymentCompleted;
    }

    public void setPaymentCompleted(Boolean paymentCompleted) {
        this.paymentCompleted = paymentCompleted;
    }

    public Boolean getRefundInProgress() {
        return refundInProgress;
    }

    public void setRefundInProgress(Boolean refundInProgress) {
        this.refundInProgress = refundInProgress;
    }

    public Boolean getMedicalTechResultCompleted() {
        return medicalTechResultCompleted;
    }

    public void setMedicalTechResultCompleted(Boolean medicalTechResultCompleted) {
        this.medicalTechResultCompleted = medicalTechResultCompleted;
    }

    public Boolean getTreatmentCompleted() {
        return treatmentCompleted;
    }

    public void setTreatmentCompleted(Boolean treatmentCompleted) {
        this.treatmentCompleted = treatmentCompleted;
    }

    public Boolean getDispenseCompleted() {
        return dispenseCompleted;
    }

    public void setDispenseCompleted(Boolean dispenseCompleted) {
        this.dispenseCompleted = dispenseCompleted;
    }

    public String getSourceSnapshot() {
        return sourceSnapshot;
    }

    public void setSourceSnapshot(String sourceSnapshot) {
        this.sourceSnapshot = sourceSnapshot;
    }

    public LocalDateTime getLastFactAt() {
        return lastFactAt;
    }

    public void setLastFactAt(LocalDateTime lastFactAt) {
        this.lastFactAt = lastFactAt;
    }
}
