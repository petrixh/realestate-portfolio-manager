# UC-009: Portfolio Dashboard

> Overview dashboard showing key metrics and alerts across the entire lease portfolio.

---

**As a** landlord, **I want to** see a dashboard with key metrics and active alerts **so that** I have a quick overview of my portfolio status and critical items needing attention.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to or start at the Dashboard
- I see key metrics including:
  - Total number of properties
  - Total number of active leases
  - Total annual rent
  - Number of current payments
  - Number of overdue payments
- I see active alerts in a prominent section
- I see upcoming expirations (leases and renewals)
- I can click on metrics to drill into detailed views
- I can navigate to other sections from the dashboard

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Metrics are calculated from current data |
| BR-02 | Dashboard shows unread alerts prominently |
| BR-03 | Upcoming items section shows next 30 days of events |

---

## Acceptance Criteria

- [ ] Dashboard displays key portfolio metrics
- [ ] Dashboard shows active and unread alerts
- [ ] Dashboard displays upcoming lease expirations and renewals
- [ ] Metrics are accurate based on current data
- [ ] User can navigate from dashboard to detailed views
- [ ] Dashboard loads quickly with current information

---

## Tests

- [ ] `PortfolioDashboardTest` — covers metric calculation and alert display

---

## UI / Routes

Main dashboard view for quick portfolio overview.

| Route | Access | Notes |
|-------|--------|-------|
| `/dashboard` | authenticated | Vaadin @Route — main entry point |
