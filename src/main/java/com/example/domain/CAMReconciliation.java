package com.example.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CAMReconciliation {
    public enum Status { PENDING, RECONCILED, COMPLETED }

    private Long id;
    private Long leaseId;
    private Integer fiscalYear;
    private BigDecimal estimatedCharges;
    private BigDecimal actualCharges;
    private LocalDate reconciliationDate;
    private BigDecimal balanceDue;
    private Status status = Status.PENDING;

    public CAMReconciliation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLeaseId() { return leaseId; }
    public void setLeaseId(Long leaseId) { this.leaseId = leaseId; }
    public Integer getFiscalYear() { return fiscalYear; }
    public void setFiscalYear(Integer fiscalYear) { this.fiscalYear = fiscalYear; }
    public BigDecimal getEstimatedCharges() { return estimatedCharges; }
    public void setEstimatedCharges(BigDecimal estimatedCharges) { this.estimatedCharges = estimatedCharges; }
    public BigDecimal getActualCharges() { return actualCharges; }
    public void setActualCharges(BigDecimal actualCharges) { this.actualCharges = actualCharges; }
    public LocalDate getReconciliationDate() { return reconciliationDate; }
    public void setReconciliationDate(LocalDate reconciliationDate) { this.reconciliationDate = reconciliationDate; }
    public BigDecimal getBalanceDue() { return balanceDue; }
    public void setBalanceDue(BigDecimal balanceDue) { this.balanceDue = balanceDue; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public void recalcBalance() {
        if (estimatedCharges != null && actualCharges != null) {
            this.balanceDue = actualCharges.subtract(estimatedCharges);
            if (this.status == Status.PENDING) this.status = Status.RECONCILED;
        }
    }
}
