# Data Model

> Entity definitions and relationships. Evolves as features are added.

| Entity | Key Fields | Relationships |
|--------|-----------|------------------|
| **Property** | id, name, address, city, state, zipCode, squareFootage, createdDate | Has many Leases; Has many MaintenanceRequests |
| **Tenant** | id, name, email, phone, businessType, createdDate | Has many Leases; Has many MaintenanceRequests |
| **Lease** | id, leaseNumber, startDate, endDate, renewalDeadlineDate, annualRent, rentFrequency, status, notes, documentPath | Belongs to Property; Belongs to Tenant; Has many CAMReconciliations |
| **RentRoll** | id, leaseId, rentAmount, dueDate, paidDate, status, notes | Belongs to Lease |
| **CAMReconciliation** | id, leaseId, fiscalYear, estimatedCharges, actualCharges, reconciliationDate, balanceDue, status | Belongs to Lease |
| **MaintenanceRequest** | id, propertyId, tenantId, description, priority, status, requestDate, completionDate, notes | Belongs to Property; Belongs to Tenant |
| **Document** | id, leaseId, documentType, fileName, uploadDate, documentPath | Belongs to Lease |
| **Alert** | id, type, leaseId, message, createdDate, isRead | Belongs to Lease |
