# Implementation Plan: 政企黑名单管理

**Branch**: `001-gov-enterprise-blacklist` | **Date**: 2026-08-12 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-gov-enterprise-blacklist/spec.md`

## Summary

Implement government/enterprise blacklist CRUD for backend operators: list with
search/filter/sort/pagination, create, update (BR number immutable), and logical delete.
Greenfield implementation in `demosdd` as a single-deployable monolith: Java 17 Spring Boot
backend + Vue 3 frontend. No microservices, queues, or approval workflows.

## Technical Context

**Language/Version**: Java 17 (backend), TypeScript (frontend)

**Primary Dependencies**: Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Validation,
Spring Security, Flyway, springdoc-openapi; Vue 3, Vite 5, Element Plus, axios, vue-router

**Storage**: H2 (file mode, dev/test); schema via Flyway migrations in
`backend/src/main/resources/db/migration/`

**Testing**: JUnit 5 + Mockito + AssertJ + MockMvc (backend); Vitest + @vue/test-utils
(frontend)

**Target Platform**: Web admin (desktop browser); backend JAR on Linux/Windows; frontend static
assets via Vite build

**Project Type**: Web application (frontend + backend, monolithic deployment)

**Performance Goals**: List first screen interactive within 3 seconds under normal network
(default page size 20)

**Constraints**: Single Spring Boot process; REST API v1; logical delete only; CSRF on write
operations; structured JSON logging on write paths; Makefile commands identical for local and CI

**Scale/Scope**: One feature module (~4 user stories, 4 API endpoints, 2 Vue pages); expected
record volume < 100k active entries for v1

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Pre-Design | Post-Design | Notes |
|-----------|------------|-------------|-------|
| I. Do Not Distribute by Default | PASS | PASS | Single Spring Boot JAR + static frontend; no new services/queues |
| II. Optimize for Deletion | PASS | PASS | Flat package layout under `blacklist/`; no plugin frameworks |
| III. Explicit Dependencies | PASS | PASS | Constructor injection in services; validators injected |
| IV. Contract at Boundary | PASS | PASS | OpenAPI 3.0 v1 in `contracts/`; DTO ↔ Entity mapping in `api/` layer |
| V. Test Transformation | PASS | PASS | Unit tests for `BrNumberValidator`/service rules; integration tests for API |
| VI. Structured Events | PASS | PASS | Write ops log JSON with request_id, operator_id, action, record_id, br_number |
| VII. Recovery Over Prevention | PASS | PASS | Flyway expand-only migrations; rollback = redeploy previous JAR |
| VIII. Attention Is Finite | PASS | PASS | No new alerts in v1; errors surfaced to user via API envelope |
| IX. Value at User | PASS | PASS | quickstart.md defines deploy verification steps |
| X. Commands Discoverable | PASS | PASS | Root `Makefile`: `make test`, `make backend-test`, etc. |

**Gate result**: PASS — no Complexity Tracking entries required.

## Project Structure

### Documentation (this feature)

```text
specs/001-gov-enterprise-blacklist/
├── plan.md              # This file
├── research.md          # Phase 0
├── data-model.md        # Phase 1
├── quickstart.md        # Phase 1
├── contracts/           # Phase 1 — OpenAPI
│   └── openapi.yaml
└── tasks.md             # Phase 2 (/speckit-tasks — not yet created)
```

### Source Code (repository root)

```text
demosdd/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/demosdd/blacklist/
│       │   ├── BlacklistApplication.java
│       │   ├── api/              # REST Controller + DTO (v1)
│       │   ├── domain/           # Entity, enums, BrNumberValidator
│       │   ├── service/          # BlacklistService
│       │   ├── repository/       # BlacklistEntryRepository
│       │   ├── security/         # SecurityConfig, roles
│       │   └── config/           # Web, CORS, OpenAPI, logging
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/
│       └── test/java/com/demosdd/blacklist/
│           ├── unit/             # BrNumberValidator, service rules
│           └── integration/      # MockMvc API tests
├── frontend/
│   ├── package.json
│   └── src/
│       ├── pages/gov-enterprise-blacklist/
│       │   ├── BlacklistListPage.vue
│       │   ├── BlacklistFormDialog.vue
│       │   └── api/blacklistApi.ts
│       ├── components/
│       ├── router/
│       └── main.ts
├── Makefile
└── specs/001-gov-enterprise-blacklist/
```

**Structure Decision**: Web application split — Option 2 pattern. Backend owns persistence
and business rules; frontend consumes REST API v1. Development: Vite dev server proxies
`/api` to `localhost:8080`.

## Complexity Tracking

> No constitution violations requiring justification.
