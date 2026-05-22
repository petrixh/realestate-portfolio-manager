package com.example.domain;

import java.time.LocalDate;

public class Alert {
    public enum Type { LEASE_EXPIRING, RENEWAL_DEADLINE, RENT_OVERDUE }

    private Long id;
    private Type type;
    private Long leaseId;
    private String message;
    private LocalDate createdDate;
    private boolean read;

    public Alert() {}

    public Alert(Type type, Long leaseId, String message) {
        this.type = type;
        this.leaseId = leaseId;
        this.message = message;
        this.createdDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public Long getLeaseId() { return leaseId; }
    public void setLeaseId(Long leaseId) { this.leaseId = leaseId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
