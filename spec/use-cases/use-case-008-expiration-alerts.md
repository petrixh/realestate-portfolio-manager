# UC-008: Expiration Alerts

> Automated alerts for upcoming lease expirations and renewal deadlines.

---

**As a** landlord, **I want to** receive alerts about upcoming lease expirations and renewal deadlines **so that** I don't miss critical dates and can plan ahead for renewals or transitions.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I log into the application
- I see an alerts panel showing upcoming expiring leases and renewal deadlines
- Alerts are automatically created when:
  - A lease renewal deadline is within 90 days
  - A lease end date is within 30 days
  - A rent payment is overdue
- I can click on an alert to navigate to the relevant lease
- I can mark alerts as read to dismiss them
- Alerts remain visible until I dismiss them

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Alerts are automatically generated for expiring leases (within 30 days of end date) |
| BR-02 | Alerts are automatically generated for renewal deadlines (within 90 days) |
| BR-03 | Alerts are created for overdue rent payments |
| BR-04 | Alerts remain in the system until manually marked as read |

---

## Acceptance Criteria

- [ ] System automatically creates alerts for upcoming lease expirations
- [ ] System automatically creates alerts for approaching renewal deadlines
- [ ] System automatically creates alerts for overdue rent payments
- [ ] User can view all active alerts on dashboard
- [ ] User can mark alerts as read
- [ ] Alert includes relevant lease and tenant information
- [ ] User can navigate from alert to relevant lease

---

## Tests

- [ ] `ExpirationAlertsTest` — covers alert generation, display, and dismissal

---

## UI / Routes

Alerts displayed on dashboard and accessible throughout the application.

| Route | Access | Notes |
|-------|--------|-------|
| `/dashboard` | authenticated | Vaadin @Route — alerts visible in panel |
| `/alerts` | authenticated | Vaadin @Route — alerts list view |
