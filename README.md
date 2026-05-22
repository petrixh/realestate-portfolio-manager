# Lease Portfolio Manager

A commercial real-estate lease portfolio app built with **Vaadin Flow 25** + **Spring Boot 4** on **Java 25**. Landlords and admin staff track properties, tenants, leases, rent rolls, CAM reconciliations, maintenance requests, documents, and lease-expiration alerts — all in a single application.

The full functional specification lives in [`spec/`](spec/); the app implements all nine use cases (UC-001 … UC-009).

## Look and feel

### Dashboard

Portfolio-wide overview: counts, total annual rent, paid/overdue payment tallies, active alerts, and upcoming expirations.

![Dashboard](docs/images/dashboard.png)

### Leases

List of every lease with property, tenant, dates, annual rent, and a computed status badge (`active`, `expiring soon`, `expired`, `renewed`). Filter by status from the toolbar.

![Leases list](docs/images/leases.png)

### Lease detail

A tabbed detail view holds the four lease-scoped sub-views from the spec — **Details**, **Rent roll**, **CAM**, **Documents** — and the paths `/leases/{id}/rent-roll`, `/cam`, `/documents` deep-link to the right tab.

![Lease detail](docs/images/lease-detail.png)

### Maintenance

Property-scoped requests with priority (low / medium / high / urgent) and lifecycle status (open / in progress / completed). Toolbar filters by both.

![Maintenance requests](docs/images/maintenance.png)

## Running it

```bash
./mvnw                            # dev mode (default goal: spring-boot:run)
./mvnw test                       # run all tests
./mvnw test -Dtest=ViewSmokeTest  # run only the route smoke test
./mvnw clean package              # production build (JAR in target/)
```

The dev environment used to build this repo only has JDK 21, even though `pom.xml` targets Java 25. Until JDK 25 is on `$PATH`, pass `-Djava.version=21`:

```bash
./mvnw -Djava.version=21
```

Then visit <http://localhost:8080>. A `DataSeeder` populates a handful of properties, tenants, leases, rent payments, CAM rows, and maintenance requests on every start.

For more, see [DEVELOPMENT.md](DEVELOPMENT.md) (build details) and [CLAUDE.md](CLAUDE.md) (conventions and architectural rules for AI agents working in this repo).

## Architecture sketch

- **Storage** — in-memory `ConcurrentHashMap`-backed repositories (`InMemoryRepository<T>` + one `@Repository` per entity). The architecture spec lists a database as `[e.g. PostgreSQL, H2]`; until a concrete choice is made, the in-memory layer keeps the surface area small and `pom.xml` untouched. Data resets on restart.
- **Routing** — Vaadin Flow with URL templates (`@Route("leases/:id")`) and `BeforeEnterObserver`; navigation links pass `RouteParameters`.
- **UI** — `MainLayout` (AppLayout + SideNav), one view per route, dialogs for CRUD, `Binder` for validation. Theme is Vaadin **Aura**; CSS uses only `--aura-*` and `--vaadin-*` tokens (no `--lumo-*`).
- **Business logic** — `LeaseService` validates lease dates, generates the rent schedule, and recomputes status; `AlertService` regenerates expiration / renewal / overdue-rent alerts on demand. Both are plain `@Service` beans.

## Tests

- `ViewSmokeTest` — boots the full Spring context with `browserless-test-junit6` and navigates to every route in the app to catch view-construction regressions.

## Known limitations

- **No persistence** — data is in-memory; restarting clears all changes.
- **No authentication** — every route is `@AnonymousAllowed`. Spring Security is not on the classpath; the login flow described in `spec/architecture.md` is not wired up.
- **Document upload stores metadata only** — uploaded file bytes are not persisted to disk.
