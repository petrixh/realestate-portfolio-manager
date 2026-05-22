# Project Context

> High-level context for the project: the problem being solved, who it's for, what's in scope, and what constraints apply.

## 1. Vision

The Real Estate Lease Portfolio Manager is a comprehensive application designed to help commercial landlords efficiently manage their lease portfolios. Success means landlords can confidently track all their properties, tenants, and lease agreements in one system, with automated alerts keeping them informed of critical dates and required actions. The system should provide visibility into rent rolls, identify renewal deadlines before they arrive, manage CAM (Common Area Maintenance) reconciliations, track maintenance requests, and centrally store all lease documentation.

## 2. Users

**Landlords/Portfolio Managers** — Property owners or asset managers responsible for multiple commercial properties. They need to track lease information, monitor rent payments, manage tenant relationships, and stay on top of administrative deadlines.

**Administrative Staff** — Team members assisting with lease administration who can view and update lease documents, maintenance requests, and CAM charges under the landlord's oversight.

Both users work within the application to manage their lease portfolio and ensure smooth operations across multiple properties and tenants.

## 3. Constraints

- All data and functionality must run within the application itself — no external integrations
- The application must support multi-property management within a single portfolio
- Automated alerts are sent within the application (not via email)
- Document storage is limited to the application's file storage capability

> For technology stack and application structure details, see [`architecture.md`](architecture.md).

---

# Related Documents

- [Spec README](README.md) — process overview and workflow
- [Architecture](architecture.md) — technology stack and application structure
- [Design System](design-system.md) — theme, component usage, and visual standards
- [Use Case Template](use-cases/use-case-template.md) — template for feature specifications
- [Skills](skills/) — implementation, testing, and visual verification guides
