# Research: 政企黑名单管理

**Feature**: 001-gov-enterprise-blacklist | **Date**: 2026-08-12

All technical decisions were provided in the plan input. No NEEDS CLARIFICATION items remain.

---

## Decision 1: Backend stack

**Decision**: Java 17 + Spring Boot 3.3 + Spring Data JPA + Flyway

**Rationale**: Pure Java ecosystem; Spring Boot provides REST, validation, security, and
migration tooling in one deployable unit. Aligns with Constitution Principle I (monolith).

**Alternatives considered**:
- Plain Servlet/JSP — rejected; too much boilerplate for CRUD + security
- Quarkus — rejected; team standard is Spring; no performance trigger for alternative runtime

---

## Decision 2: Database (v1)

**Decision**: H2 file-mode database for dev/test; single `gov_enterprise_blacklist` table

**Rationale**: Zero external dependency for greenfield repo; Flyway migrations portable to
PostgreSQL/MySQL later via expand-then-contract (Principle VII).

**Alternatives considered**:
- Embedded PostgreSQL Testcontainers only — rejected for v1 simplicity; add in v2 if needed
- MySQL from day one — rejected; adds setup friction for demosdd scaffold

---

## Decision 3: Frontend stack

**Decision**: Vue 3 + TypeScript + Vite 5 + Element Plus

**Rationale**: Matches admin CRUD patterns; pages live under `frontend/src/pages/` as
required. Element Plus provides table, dialog, pagination, MessageBox out of the box.

**Alternatives considered**:
- React + Ant Design — equivalent; Vue chosen for lighter admin scaffolding
- Server-side Thymeleaf — rejected; spec requires rich list search/filter/sort UX

---

## Decision 4: Authentication & authorization (v1)

**Decision**: Spring Security HTTP Basic + in-memory users; roles `GOV_BL_VIEW`, `GOV_BL_WRITE`

**Rationale**: Greenfield repo has no existing auth module. Basic auth sufficient for v1
dev/demo; operator extracted from `SecurityContext`, not client-supplied (FR-010, FR-013).

**Alternatives considered**:
- OAuth2/SSO — deferred; no IdP in demosdd yet
- JWT stateless — acceptable v2 upgrade path

---

## Decision 5: BR number validation (v1)

**Decision**: `BrNumberValidator` interface with default implementation — non-empty, trim,
length 8–20, alphanumeric and hyphen only

**Rationale**: Spec assumes reuse of customer BR rules; no external customer service exists in
demosdd. Interface allows swap-in of real validator without changing service layer (Principle
III, IV).

**Alternatives considered**:
- Hard-coded regex inline in controller — rejected; violates testability (Principle V)
- External HTTP validation — rejected; adds network hop without justification (Principle I)

---

## Decision 6: API versioning & envelope

**Decision**: Path prefix `/api/v1`; unified response envelope; OpenAPI 3.0 with
`x-api-version: 1.0.0`

**Rationale**: Constitution Principle IV requires versioned boundary contracts. Envelope gives
frontend consistent success/error handling.

**Alternatives considered**:
- Unversioned `/api/` — rejected; violates Principle IV
- GraphQL — rejected; CRUD maps cleanly to REST; no client-specific field shaping need

---

## Decision 7: Concurrency control

**Decision**: JPA `@Version` optimistic locking on `BlacklistEntry`

**Rationale**: Spec edge case — concurrent edit returns business failure without corrupt data.

**Alternatives considered**:
- Last-write-wins — rejected; violates FR-011 silent overwrite risk
- Pessimistic DB lock — rejected; unnecessary for admin CRUD volume

---

## Decision 8: Command registry

**Decision**: Root `Makefile` with `test`, `backend-test`, `frontend-test`, `backend-run`,
`frontend-dev`

**Rationale**: Constitution Principle X — single discoverable entry; CI invokes same targets.

**Alternatives considered**:
- README-only command list — rejected; not executable
- Separate CI-only scripts — rejected; violates Principle X
