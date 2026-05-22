# UC-001: Manage Properties

> Managing commercial properties in the lease portfolio.

---

**As a** landlord, **I want to** create, view, and update property information **so that** I can maintain an accurate inventory of all properties in my portfolio.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Properties section
- I see a list of all my properties with key details (name, address, square footage)
- I can click on a property to view its full details
- I can add a new property by clicking "Add Property" and filling in address, city, state, zip code, and square footage
- I can edit any property's information and save changes
- I can see how many leases are associated with each property

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Property name and address are mandatory |
| BR-02 | Square footage must be a positive number |
| BR-03 | Properties can only be deleted if they have no active leases |

---

## Acceptance Criteria

- [ ] User can create a new property with required fields
- [ ] User can view a list of all properties with name, address, and lease count
- [ ] User can edit property details and changes are saved
- [ ] User can view property details page showing all information
- [ ] Validation prevents saving properties with missing required fields
- [ ] Property deletion is prevented if active leases exist

---

## Tests

- [ ] `ManagePropertiesTest` — covers CRUD operations and validation

---

## UI / Routes

Property management dashboard with list view and detail view.

| Route | Access | Notes |
|-------|--------|-------|
| `/properties` | authenticated | Vaadin @Route — list view |
| `/properties/{id}` | authenticated | Vaadin @Route — detail view |
