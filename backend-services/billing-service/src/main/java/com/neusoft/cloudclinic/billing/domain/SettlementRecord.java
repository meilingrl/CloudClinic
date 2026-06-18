package com.neusoft.cloudclinic.billing.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlement_record")
public class SettlementRecord extends BaseEntity {

    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @Column(name = "total_paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPaidAmount;

    @Column(name = "total_refunded_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalRefundedAmount;

    @Column(name = "total_manual_closed_refund_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalManualClosedRefundAmount = BigDecimal.ZERO;

    @Column(name = "total_invoice_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalInvoiceAmount = BigDecimal.ZERO;

    @Column(name = "adjustment_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal adjustmentAmount = BigDecimal.ZERO;

    @Column(name = "payment_count", nullable = false)
    private Integer paymentCount = 0;

    @Column(name = "refund_count", nullable = false)
    private Integer refundCount = 0;

    @Column(name = "manual_closed_refund_count", nullable = false)
    private Integer manualClosedRefundCount = 0;

    @Column(name = "invoice_count", nullable = false)
    private Integer invoiceCount = 0;

    @Column(name = "adjustment_confirmed_at")
    private LocalDateTime adjustmentConfirmedAt;

    @Column(name = "adjustment_confirmed_by", length = 64)
    private String adjustmentConfirmedBy;

    @Column(name = "adjustment_reason", length = 512)
    private String adjustmentReason;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "confirmed_by", length = 64)
    private String confirmedBy;

    @Column(name = "exported_at")
    private LocalDateTime exportedAt;

    @Column(name = "exported_by", length = 64)
    private String exportedBy;

    @Column(name = "export_format", length = 32)
    private String exportFormat;

    @Column(name = "export_count", nullable = false)
    private Integer exportCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private SettlementStatus status;

    public LocalDate getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(LocalDate settlementDate) {
        this.settlementDate = settlementDate;
    }

    public BigDecimal getTotalPaidAmount() {
        return totalPaidAmount;
    }

    public void setTotalPaidAmount(BigDecimal totalPaidAmount) {
        this.totalPaidAmount = totalPaidAmount;
    }

    public BigDecimal getTotalRefundedAmount() {
        return totalRefundedAmount;
    }

    public void setTotalRefundedAmount(BigDecimal totalRefundedAmount) {
        this.totalRefundedAmount = totalRefundedAmount;
    }

    public BigDecimal getTotalManualClosedRefundAmount() {
        return totalManualClosedRefundAmount;
    }

    public void setTotalManualClosedRefundAmount(BigDecimal totalManualClosedRefundAmount) {
        this.totalManualClosedRefundAmount = totalManualClosedRefundAmount;
    }

    public BigDecimal getTotalInvoiceAmount() {
        return totalInvoiceAmount;
    }

    public void setTotalInvoiceAmount(BigDecimal totalInvoiceAmount) {
        this.totalInvoiceAmount = totalInvoiceAmount;
    }

    public BigDecimal getAdjustmentAmount() {
        return adjustmentAmount;
    }

    public void setAdjustmentAmount(BigDecimal adjustmentAmount) {
        this.adjustmentAmount = adjustmentAmount;
    }

    public Integer getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(Integer paymentCount) {
        this.paymentCount = paymentCount;
    }

    public Integer getRefundCount() {
        return refundCount;
    }

    public void setRefundCount(Integer refundCount) {
        this.refundCount = refundCount;
    }

    public Integer getManualClosedRefundCount() {
        return manualClosedRefundCount;
    }

    public void setManualClosedRefundCount(Integer manualClosedRefundCount) {
        this.manualClosedRefundCount = manualClosedRefundCount;
    }

    public Integer getInvoiceCount() {
        return invoiceCount;
    }

    public void setInvoiceCount(Integer invoiceCount) {
        this.invoiceCount = invoiceCount;
    }

    public LocalDateTime getAdjustmentConfirmedAt() {
        return adjustmentConfirmedAt;
    }

    public void setAdjustmentConfirmedAt(LocalDateTime adjustmentConfirmedAt) {
        this.adjustmentConfirmedAt = adjustmentConfirmedAt;
    }

    public String getAdjustmentConfirmedBy() {
        return adjustmentConfirmedBy;
    }

    public void setAdjustmentConfirmedBy(String adjustmentConfirmedBy) {
        this.adjustmentConfirmedBy = adjustmentConfirmedBy;
    }

    public String getAdjustmentReason() {
        return adjustmentReason;
    }

    public void setAdjustmentReason(String adjustmentReason) {
        this.adjustmentReason = adjustmentReason;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public String getConfirmedBy() {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy) {
        this.confirmedBy = confirmedBy;
    }

    public LocalDateTime getExportedAt() {
        return exportedAt;
    }

    public void setExportedAt(LocalDateTime exportedAt) {
        this.exportedAt = exportedAt;
    }

    public String getExportedBy() {
        return exportedBy;
    }

    public void setExportedBy(String exportedBy) {
        this.exportedBy = exportedBy;
    }

    public String getExportFormat() {
        return exportFormat;
    }

    public void setExportFormat(String exportFormat) {
        this.exportFormat = exportFormat;
    }

    public Integer getExportCount() {
        return exportCount;
    }

    public void setExportCount(Integer exportCount) {
        this.exportCount = exportCount;
    }

    public SettlementStatus getStatus() {
        return status;
    }

    public void setStatus(SettlementStatus status) {
        this.status = status;
    }
}
