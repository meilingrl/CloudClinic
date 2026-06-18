package com.neusoft.cloudclinic.billing.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "invoice_record")
public class InvoiceRecord extends BaseEntity {

    @Column(name = "invoice_no", nullable = false, length = 40)
    private String invoiceNo;

    @Column(name = "charge_bill_id", nullable = false)
    private Long chargeBillId;

    @Column(name = "invoice_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal invoiceAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private InvoiceStatus status;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @Column(name = "printed_count", nullable = false)
    private Integer printedCount = 0;

    @Column(name = "last_printed_at")
    private LocalDateTime lastPrintedAt;

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public Long getChargeBillId() {
        return chargeBillId;
    }

    public void setChargeBillId(Long chargeBillId) {
        this.chargeBillId = chargeBillId;
    }

    public BigDecimal getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(BigDecimal invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Integer getPrintedCount() {
        return printedCount;
    }

    public void setPrintedCount(Integer printedCount) {
        this.printedCount = printedCount;
    }

    public LocalDateTime getLastPrintedAt() {
        return lastPrintedAt;
    }

    public void setLastPrintedAt(LocalDateTime lastPrintedAt) {
        this.lastPrintedAt = lastPrintedAt;
    }
}
