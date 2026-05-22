# UC-005: CAM Reconciliation

> Managing Common Area Maintenance charge reconciliations for tenants.

---

**As a** landlord, **I want to** track CAM charges, reconcile estimated versus actual costs, and communicate balances to tenants **so that** I can ensure fair allocation of maintenance costs.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to a specific lease detail page
- I see the CAM Reconciliation section
- I can create a new CAM reconciliation for a fiscal year
- I enter estimated charges at the start of the year
- At the end of the fiscal year, I enter actual charges and reconcile
- I can view the balance owed or credit due to the tenant
- I can mark reconciliation as completed once verified

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | CAM reconciliation must be linked to a specific lease and fiscal year |
| BR-02 | Actual charges can only be entered once estimated charges exist |
| BR-03 | Balance is calculated as actual charges minus estimated charges |

---

## Acceptance Criteria

- [ ] User can create a CAM reconciliation for a lease and fiscal year
- [ ] User can enter estimated CAM charges
- [ ] User can enter actual charges and reconcile
- [ ] System calculates balance due or credit automatically
- [ ] User can view reconciliation history for each lease
- [ ] User cannot duplicate reconciliations for same lease and fiscal year

---

## Tests

- [ ] `CAMReconciliationTest` — covers creation, balance calculation, and history

---

## UI / Routes

CAM reconciliation management within lease details.

| Route | Access | Notes |
|-------|--------|-------|
| `/leases/{id}/cam` | authenticated | Vaadin @Route — CAM reconciliation view |
