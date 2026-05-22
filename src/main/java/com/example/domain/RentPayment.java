package com.example.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RentPayment {
    public enum Status { PAID, PENDING, OVERDUE }

    private Long id;
    private Long leaseId;
    private BigDecimal rentAmount;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private Status status = Status.PENDING;
    private String notes;

    public RentPayment() {}

    public RentPayment(Long leaseId, BigDecimal rentAmount, LocalDate dueDate) {
        this.leaseId = leaseId;
        this.rentAmount = rentAmount;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLeaseId() { return leaseId; }
    public void setLeaseId(Long leaseId) { this.leaseId = leaseId; }
    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDate paidDate) { this.paidDate = paidDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Status computeStatus(LocalDate today) {
        if (paidDate != null) return Status.PAID;
        if (dueDate != null && today.isAfter(dueDate)) return Status.OVERDUE;
        return Status.PENDING;
    }
}
