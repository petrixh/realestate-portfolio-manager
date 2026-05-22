package com.example.domain;

import java.time.LocalDate;

public class MaintenanceRequest {
    public enum Priority { LOW, MEDIUM, HIGH, URGENT }
    public enum Status { OPEN, IN_PROGRESS, COMPLETED }

    private Long id;
    private Long propertyId;
    private Long tenantId;
    private String description;
    private Priority priority = Priority.MEDIUM;
    private Status status = Status.OPEN;
    private LocalDate requestDate;
    private LocalDate completionDate;
    private String notes;

    public MaintenanceRequest() {
        this.requestDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPropertyId() { return propertyId; }
    public void setPropertyId(Long propertyId) { this.propertyId = propertyId; }
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) {
        this.status = status;
        if (status == Status.COMPLETED && this.completionDate == null) {
            this.completionDate = LocalDate.now();
        } else if (status != Status.COMPLETED) {
            this.completionDate = null;
        }
    }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
