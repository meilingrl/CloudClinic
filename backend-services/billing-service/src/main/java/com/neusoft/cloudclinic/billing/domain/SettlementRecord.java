package com.neusoft.cloudclinic.billing.domain;

import com.neusoft.cloudclinic.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "settlement_record")
public class SettlementRecord extends BaseEntity {

    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @Column(name = "total_paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPaidAmount;

    @Column(name = "total_refunded_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalRefundedAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private SettlementStatus status;
}
