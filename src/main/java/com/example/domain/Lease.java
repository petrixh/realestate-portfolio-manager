package com.example.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Lease {
    public enum Status { ACTIVE, EXPIRING_SOON, EXPIRED, RENEWED }
    public enum RentFrequency { MONTHLY, QUARTERLY, ANNUALLY }

    private Long id;
    private String leaseNumber;
    private Long propertyId;
    private Long tenantId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate renewalDeadlineDate;
    private BigDecimal annualRent;
    private RentFrequency rentFrequency = RentFrequency.MONTHLY;
    private Status status = Status.ACTIVE;
    private String notes;
    private String documentPath;

    public Lease() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLeaseNumber() { return leaseNumber; }
    public void setLeaseNumber(String leaseNumber) { this.leaseNumber = leaseNumber; }
    public Long getPropertyId() { return propertyId; }
    public void setPropertyId(Long propertyId) { this.propertyId = propertyId; }
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalDate getRenewalDeadlineDate() { return renewalDeadlineDate; }
    public void setRenewalDeadlineDate(LocalDate renewalDeadlineDate) { this.renewalDeadlineDate = renewalDeadlineDate; }
    public BigDecimal getAnnualRent() { return annualRent; }
    public void setAnnualRent(BigDecimal annualRent) { this.annualRent = annualRent; }
    public RentFrequency getRentFrequency() { return rentFrequency; }
    public void setRentFrequency(RentFrequency rentFrequency) { this.rentFrequency = rentFrequency; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getDocumentPath() { return documentPath; }
    public void setDocumentPath(String documentPath) { this.documentPath = documentPath; }

    public BigDecimal periodicRentAmount() {
        if (annualRent == null) return BigDecimal.ZERO;
        return switch (rentFrequency) {
            case MONTHLY -> annualRent.divide(BigDecimal.valueOf(12), 2, java.math.RoundingMode.HALF_UP);
            case QUARTERLY -> annualRent.divide(BigDecimal.valueOf(4), 2, java.math.RoundingMode.HALF_UP);
            case ANNUALLY -> annualRent;
        };
    }

    public Status computeStatus(LocalDate today) {
        if (status == Status.RENEWED) return Status.RENEWED;
        if (endDate == null) return Status.ACTIVE;
        if (today.isAfter(endDate)) return Status.EXPIRED;
        if (!today.isAfter(endDate.minusDays(30))) {
            // before the 30-day window
            if (today.isBefore(endDate.minusDays(30))) return Status.ACTIVE;
        }
        return today.isAfter(endDate.minusDays(30)) ? Status.EXPIRING_SOON : Status.ACTIVE;
    }
}
