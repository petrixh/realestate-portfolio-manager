# UC-006: Maintenance Requests

> Managing and tracking maintenance requests for properties and tenants.

---

**As a** landlord or maintenance staff member, **I want to** create, track, and update maintenance requests **so that** I can ensure properties are maintained and tenant issues are resolved promptly.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Maintenance Requests section
- I see a list of all maintenance requests with status and priority
- I can create a new request by selecting a property, optionally associating a tenant, and describing the issue
- I set priority level (low, medium, high, urgent)
- I can update request status as work progresses (open, in-progress, completed)
- I can see completion dates and notes on completed requests
- I can filter requests by property, status, or priority

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Maintenance request must be linked to at least one property |
| BR-02 | Priority levels are: low, medium, high, urgent |
| BR-03 | Status values are: open, in-progress, completed |
| BR-04 | Completion date is recorded when status is marked as completed |

---

## Acceptance Criteria

- [ ] User can create a maintenance request with description and priority
- [ ] User can update request status and add notes
- [ ] User can view all requests with filters for status and priority
- [ ] Completion date is automatically recorded when marked complete
- [ ] User can see priority indicators in list view
- [ ] User can optionally associate request with a specific tenant

---

## Tests

- [ ] `MaintenanceRequestsTest` — covers creation, status updates, and filtering

---

## UI / Routes

Maintenance request management with list and detail views.

| Route | Access | Notes |
|-------|--------|-------|
| `/maintenance` | authenticated | Vaadin @Route — list view with filters |
| `/maintenance/{id}` | authenticated | Vaadin @Route — detail view |
