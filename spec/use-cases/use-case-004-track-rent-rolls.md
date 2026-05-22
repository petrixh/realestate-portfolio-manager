# UC-004: Track Rent Rolls

> Recording and tracking rent payments for each lease.

---

**As a** landlord, **I want to** record rent payments and track payment status **so that** I know which tenants are current, past due, or behind on payments.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to a specific lease detail page
- I see the Rent Roll section showing all scheduled payments
- I can view payment due dates, amounts, and payment status
- I can record a rent payment by entering the amount paid and payment date
- I can view which payments are current, overdue, or pending
- I can generate a rent roll summary showing all active rents

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Rent amount is determined by the lease annual rent and frequency |
| BR-02 | Payment status is "paid", "pending", or "overdue" based on current date |
| BR-03 | Multiple payments can be recorded for the same period if correcting overpayments |

---

## Acceptance Criteria

- [ ] User can view all rent payments for a lease with dates and amounts
- [ ] User can record a rent payment and mark it as paid
- [ ] Payment status automatically updates based on due date and payment date
- [ ] User can view rent roll summary showing payment status across all leases
- [ ] System identifies overdue payments automatically
- [ ] User can see payment history for each lease

---

## Tests

- [ ] `TrackRentRollsTest` — covers payment recording, status updates, and summary generation

---

## UI / Routes

Rent tracking integrated into lease details and summary dashboard.

| Route | Access | Notes |
|-------|--------|-------|
| `/leases/{id}/rent-roll` | authenticated | Vaadin @Route — rent payment view |
| `/dashboard/rent-summary` | authenticated | Vaadin @Route — portfolio-wide summary |
