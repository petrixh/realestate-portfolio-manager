# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Spec-Driven Workflow

This is a **spec-driven** project: files in `spec/` are the single source of truth, not chat history. When the user asks for a feature, the expected flow is:

1. A use case lives at `spec/use-cases/use-case-NNN-short-name.md` (use `/new-use-case` to create one).
2. Implement it with `/implement-use-case <name-or-number>` — this skill drives code, visual verification (Playwright), tests, and commit. The sub-skills `/visual-verification` and `/use-case-tests` are invoked by it; only call them directly when running a single step.
3. If the AI keeps getting something wrong, the fix is almost always to sharpen a rule in `spec/project-context.md`, `spec/architecture.md`, `spec/datamodel/datamodel.md`, `spec/design-system.md`, or this file — not to repeat the instruction in chat.

**Do not modify `pom.xml`, `vite.config.ts`, or `spec/architecture.md` without asking the user first.**

## Build, Run, Test

```bash
./mvnw                            # Dev mode (default goal: spring-boot:run), serves on :8080
./mvnw clean package              # Production build (JAR in target/)
./mvnw test                       # All tests
./mvnw test -Dtest=ClassName      # Single test class
./mvnw test -Dtest=ClassName#m    # Single test method
```

Port is overridable via `PORT` env var. Docker: `docker build -t my-application:latest .` (pass `--secret id=proKey,src=$HOME/.vaadin/proKey` for commercial components).

## Stack & Versions

- **Java 25**, **Spring Boot 4.0.6**, **Vaadin 25.1.5** (Vaadin's `pom.xml` is the source of truth for versions).
- Server-side **Vaadin Flow** for admin views; client-side **Hilla React** for public views.
- Tests: JUnit 5, Vaadin `browserless-test-junit6`, Vitest (for React views).
- Base package: `com.example` (entry: `src/main/java/com/example/Application.java`).
- Vaadin `allowed-packages` is set to `com.vaadin,org.vaadin,com.flowingcode,com.example` in `application.properties` — new code must live under `com.example.*` or it won't be scanned.

## Architectural Conventions (non-obvious)

- **Routing split**: Vaadin Flow views use `@Route`. Hilla React views use **file-based routing under `src/main/frontend/views/`** — do not edit `src/main/frontend/routes.tsx`.
- **UI state = Signals**. Non-shared signals by default; switch to shared signals only when state must cross sessions, and add `@Push` on `Application` when you do.
- **Security**: Spring Security via `VaadinSecurityConfigurer`. Public endpoints/routes use `@AnonymousAllowed`; admin Flow routes use `@RolesAllowed("ADMIN")`. Login is a Vaadin `LoginForm` at `/login`.
- **Package layout per feature**: `com.example.<feature>/` containing `<Feature>View.java`, `<Feature>Service.java` (`@Service`), `<Feature>Repository.java` (Spring Data).

## Design System — Aura, not Lumo

The theme is **Vaadin Aura** (`@StyleSheet(Aura.STYLESHEET)` on `Application`). Aura and Lumo are **incompatible** — never use `--lumo-*` variables. Use:

- `--aura-*` for Aura-specific tokens (typography, shadows, accent colors).
- `--vaadin-*` for shared base tokens (spacing, radius, base colors).
- Aura font-size tokens (`--aura-font-size-xs..xl`) instead of hard-coded `px`/`rem`/`em`.

Custom CSS lives at `src/main/resources/META-INF/resources/styles.css`. See `spec/design-system.md` for the full token list.

## MCP Servers Available

`.mcp.json` wires two MCP servers that Claude should use proactively:

- **Vaadin** (`https://mcp.vaadin.com/docs`) — component APIs, theming, version compatibility. Prefer this over web search for Vaadin questions.
- **playwright** — used by `/visual-verification` to drive a real browser against the running app.
