# UC-002: Manage Tenants

> Managing tenant information in the lease portfolio.

---

**As a** landlord, **I want to** create, view, and update tenant information **so that** I can maintain accurate contact details and business information for all tenants.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Tenants section
- I see a list of all tenants with their names and contact information
- I can click on a tenant to view their complete profile
- I can add a new tenant by entering name, email, phone, and business type
- I can edit tenant information and save changes
- I can see which properties and leases are associated with each tenant

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Tenant name is mandatory |
| BR-02 | Email must be valid format if provided |
| BR-03 | Tenants can only be deleted if they have no active leases |

---

## Acceptance Criteria

- [ ] User can create a new tenant with required fields
- [ ] User can view a list of all tenants with name and contact info
- [ ] User can edit tenant details and changes are saved
- [ ] User can view tenant profile showing associated leases
- [ ] Email validation prevents invalid formats
- [ ] Tenant deletion is prevented if active leases exist

---

## Tests

- [ ] `ManageTenantsTest` — covers tenant CRUD and validation

---

## UI / Routes

Tenant management dashboard with list and profile views.

| Route | Access | Notes |
|-------|--------|-------|
| `/tenants` | authenticated | Vaadin @Route — list view |
| `/tenants/{id}` | authenticated | Vaadin @Route — profile view |
