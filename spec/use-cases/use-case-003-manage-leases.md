# UC-003: Manage Leases

> Creating and managing lease agreements between properties and tenants.

---

**As a** landlord, **I want to** create, view, and update lease agreements **so that** I have a complete record of all lease terms, rent amounts, and critical dates.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Leases section
- I see a list of all leases with key details (lease number, property, tenant, dates)
- I can click on a lease to view full agreement details
- I can create a new lease by selecting a property, tenant, and entering lease terms (start date, end date, annual rent, renewal deadline)
- I can edit lease information and save changes
- I can view lease status (active, expiring soon, expired, or renewed)
- I can upload and manage lease documents

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Lease must be linked to both a property and a tenant |
| BR-02 | End date must be after start date |
| BR-03 | Renewal deadline cannot be after the lease end date |
| BR-04 | Lease status is automatically calculated based on current date and end date |

---

## Acceptance Criteria

- [ ] User can create a lease by selecting property, tenant, and entering terms
- [ ] User can view list of all leases with status indicators
- [ ] User can edit lease details and changes are saved
- [ ] Validation prevents end date before start date
- [ ] Validation prevents renewal deadline after lease end date
- [ ] Lease status automatically updates based on dates
- [ ] User can view full lease details including documents

---

## Tests

- [ ] `ManageLeasesTest` — covers lease CRUD, date validation, and status calculation

---

## UI / Routes

Lease management interface with list and detail views.

| Route | Access | Notes |
|-------|--------|-------|
| `/leases` | authenticated | Vaadin @Route — list view with filtering |
| `/leases/{id}` | authenticated | Vaadin @Route — detail view |
