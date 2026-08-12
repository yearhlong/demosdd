# Tasks: 政企黑名单管理

**Input**: Design documents from `/specs/001-gov-enterprise-blacklist/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md

**Tests**: Included per constitution Principle V (unit tests for validation/service logic; MockMvc integration tests for API boundaries).

**Organization**: Tasks grouped by user story (P1→P4). MVP = Phase 3 (US1 only).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no incomplete dependencies)
- **[Story]**: US1–US4 maps to spec user stories
- Every task includes an exact file path

## Path Conventions

- Backend: `backend/src/main/java/com/demosdd/blacklist/`
- Backend tests: `backend/src/test/java/com/demosdd/blacklist/`
- Frontend pages: `frontend/src/pages/gov-enterprise-blacklist/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project scaffolding and discoverable commands (Principle X)

- [X] T001 Create root `Makefile` with targets `test`, `backend-test`, `frontend-test`, `backend-run`, `frontend-dev` per `specs/001-gov-enterprise-blacklist/quickstart.md`
- [X] T002 Create `backend/pom.xml` with Java 17, Spring Boot 3.3, JPA, Security, Validation, Flyway, H2, springdoc-openapi, JUnit 5, Mockito, AssertJ
- [X] T003 Create `backend/src/main/java/com/demosdd/blacklist/BlacklistApplication.java` Spring Boot entry point
- [X] T004 [P] Create `frontend/package.json` with Vue 3, TypeScript, Vite 5, Element Plus, axios, vue-router, Vitest, @vue/test-utils
- [X] T005 [P] Create `frontend/vite.config.ts` with `/api` proxy to `http://localhost:8080` and Vitest config
- [X] T006 [P] Create `frontend/index.html` and `frontend/tsconfig.json`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure MUST complete before any user story

**⚠️ CRITICAL**: No user story work until this phase checkpoint passes

- [X] T007 Create Flyway migration `backend/src/main/resources/db/migration/V1__create_gov_enterprise_blacklist.sql` per `data-model.md`
- [X] T008 Create `backend/src/main/resources/application.yml` (H2 file datasource, JPA, Flyway, server port 8080)
- [X] T009 [P] Create `backend/src/main/java/com/demosdd/blacklist/domain/BlacklistType.java` enum (ARREARS_MALICIOUS, COMPLAINT, FRAUD, OTHER)
- [X] T010 [P] Create `backend/src/main/java/com/demosdd/blacklist/domain/RecordStatus.java` enum (ACTIVE, INACTIVE)
- [X] T011 Create `backend/src/main/java/com/demosdd/blacklist/domain/BlacklistEntry.java` JPA entity with `@Version` per `data-model.md`
- [X] T012 Create `backend/src/main/java/com/demosdd/blacklist/repository/BlacklistEntryRepository.java` with ACTIVE queries and duplicate-check methods
- [X] T013 [P] Create `backend/src/main/java/com/demosdd/blacklist/domain/BrNumberValidator.java` interface and `DefaultBrNumberValidator.java` (8–20 chars, alphanumeric/hyphen)
- [X] T014 [P] Create `backend/src/main/java/com/demosdd/blacklist/api/dto/ApiResponse.java` and `ErrorBody.java` unified envelope per `contracts/openapi.yaml`
- [X] T015 [P] Create `backend/src/main/java/com/demosdd/blacklist/api/dto/BlacklistEntryResponse.java` and `PageResponse.java`
- [X] T016 Create `backend/src/main/java/com/demosdd/blacklist/api/GlobalExceptionHandler.java` mapping VALIDATION_ERROR, DUPLICATE_ENTRY, NOT_FOUND, FORBIDDEN, CONFLICT
- [X] T017 Create `backend/src/main/java/com/demosdd/blacklist/security/SecurityConfig.java` with HTTP Basic, CSRF, roles GOV_BL_VIEW / GOV_BL_WRITE, in-memory users viewer/operator
- [X] T018 [P] Create `backend/src/main/java/com/demosdd/blacklist/config/WebConfig.java` CORS for Vite dev origin
- [X] T019 [P] Create `backend/src/main/java/com/demosdd/blacklist/config/OpenApiConfig.java` for springdoc OpenAPI 3
- [X] T020 [P] Create `backend/src/main/java/com/demosdd/blacklist/config/LoggingConfig.java` structured JSON fields (request_id, operator_id, action, record_id, br_number)
- [X] T021 Create `backend/src/main/java/com/demosdd/blacklist/service/BlacklistService.java` skeleton with constructor-injected repository and validator
- [X] T022 [P] Create `frontend/src/main.ts` Vue app bootstrap with Element Plus
- [X] T023 [P] Create `frontend/src/router/index.ts` with route `/gov-enterprise-blacklist`
- [X] T024 [P] Create `frontend/src/api/httpClient.ts` axios instance with Basic auth helper
- [X] T025 [P] Create unit test `backend/src/test/java/com/demosdd/blacklist/unit/BrNumberValidatorTest.java` covering valid/invalid BR formats

**Checkpoint**: Foundation ready — user story phases may begin

---

## Phase 3: User Story 1 - 查看与检索黑名单列表 (Priority: P1) 🎯 MVP

**Goal**: Authorized users browse ACTIVE blacklist entries with search, filter, sort, pagination

**Independent Test**: Login as `viewer`/`viewer`, open `/gov-enterprise-blacklist`, verify list columns, keyword search, type filter, sort by operatedAt, pagination — no write operations required

### Tests for User Story 1

- [X] T026 [P] [US1] Create unit test `backend/src/test/java/com/demosdd/blacklist/unit/BlacklistServiceListTest.java` for ACTIVE-only filter, keyword, type filter, sort, page size 20
- [X] T027 [P] [US1] Create integration test `backend/src/test/java/com/demosdd/blacklist/integration/BlacklistListApiTest.java` MockMvc GET `/api/v1/gov-enterprise-blacklist` (200, pagination, 403 for anonymous)

### Implementation for User Story 1

- [X] T028 [US1] Implement `listEntries` in `backend/src/main/java/com/demosdd/blacklist/service/BlacklistService.java` (ACTIVE only, keyword on brNumber/reason, blacklistType filter, sort, page default size 20)
- [X] T029 [US1] Implement GET handler in `backend/src/main/java/com/demosdd/blacklist/api/BlacklistController.java` per `contracts/openapi.yaml` requiring GOV_BL_VIEW
- [X] T030 [P] [US1] Create `frontend/src/pages/gov-enterprise-blacklist/api/blacklistApi.ts` with `listBlacklistEntries(params)` calling GET `/api/v1/gov-enterprise-blacklist`
- [X] T031 [US1] Create `frontend/src/pages/gov-enterprise-blacklist/BlacklistListPage.vue` with Element Plus Table, search input, type filter, sort, pagination, empty state
- [X] T032 [US1] Wire route in `frontend/src/router/index.ts` to `BlacklistListPage.vue`

**Checkpoint**: US1 MVP complete — validate with `make backend-run` + `make frontend-dev` and quickstart list curl

---

## Phase 4: User Story 2 - 新增黑名单记录 (Priority: P2)

**Goal**: Authorized writers create ACTIVE entries with validation and duplicate ACTIVE rejection; allow re-create after INACTIVE

**Independent Test**: Login as `operator`/`operator`, add valid entry, verify list refresh; test duplicate ACTIVE rejection and INACTIVE re-add per spec acceptance scenarios

### Tests for User Story 2

- [X] T033 [P] [US2] Create unit test `backend/src/test/java/com/demosdd/blacklist/unit/BlacklistServiceCreateTest.java` (duplicate ACTIVE, re-add after INACTIVE, operator/operatedAt auto-set)
- [X] T034 [P] [US2] Create integration test `backend/src/test/java/com/demosdd/blacklist/integration/BlacklistCreateApiTest.java` MockMvc POST (201, 400, 409, 403 viewer)

### Implementation for User Story 2

- [X] T035 [P] [US2] Create `backend/src/main/java/com/demosdd/blacklist/api/dto/CreateBlacklistRequest.java` with Bean Validation
- [X] T036 [US2] Implement `createEntry` in `backend/src/main/java/com/demosdd/blacklist/service/BlacklistService.java` with ACTIVE uniqueness check and structured create log event
- [X] T037 [US2] Implement POST handler in `backend/src/main/java/com/demosdd/blacklist/api/BlacklistController.java` requiring GOV_BL_WRITE
- [X] T038 [P] [US2] Add `createBlacklistEntry` to `frontend/src/pages/gov-enterprise-blacklist/api/blacklistApi.ts`
- [X] T039 [US2] Create `frontend/src/pages/gov-enterprise-blacklist/BlacklistFormDialog.vue` create mode (brNumber, blacklistType, reason, remark fields, client validation)
- [X] T040 [US2] Integrate create dialog and success/error ElMessage in `frontend/src/pages/gov-enterprise-blacklist/BlacklistListPage.vue`; hide 新增 button without GOV_BL_WRITE

**Checkpoint**: US1 + US2 independently testable

---

## Phase 5: User Story 3 - 修改黑名单记录 (Priority: P3)

**Goal**: Update blacklistType, reason, remark on ACTIVE records; BR number read-only; optimistic lock on conflict

**Independent Test**: Edit existing row, confirm BR disabled, save updates operatedAt/operator; verify 404 on INACTIVE record

### Tests for User Story 3

- [X] T041 [P] [US3] Create unit test `backend/src/test/java/com/demosdd/blacklist/unit/BlacklistServiceUpdateTest.java` (brNumber immutable, version conflict, INACTIVE not found)
- [X] T042 [P] [US3] Create integration test `backend/src/test/java/com/demosdd/blacklist/integration/BlacklistUpdateApiTest.java` MockMvc PUT (200, 404, 409)

### Implementation for User Story 3

- [X] T043 [P] [US3] Create `backend/src/main/java/com/demosdd/blacklist/api/dto/UpdateBlacklistRequest.java` with version field
- [X] T044 [US3] Implement `updateEntry` in `backend/src/main/java/com/demosdd/blacklist/service/BlacklistService.java` with optimistic locking and structured update log event
- [X] T045 [US3] Implement PUT `/{id}` in `backend/src/main/java/com/demosdd/blacklist/api/BlacklistController.java`
- [X] T046 [P] [US3] Add `updateBlacklistEntry` to `frontend/src/pages/gov-enterprise-blacklist/api/blacklistApi.ts`
- [X] T047 [US3] Extend `frontend/src/pages/gov-enterprise-blacklist/BlacklistFormDialog.vue` edit mode with brNumber disabled and version passthrough

**Checkpoint**: US1–US3 independently testable

---

## Phase 6: User Story 4 - 逻辑删除黑名单记录 (Priority: P4)

**Goal**: Logical delete with confirmation dialog; status → INACTIVE; record hidden from list

**Independent Test**: Delete with confirm removes row; cancel keeps row; 404 when already INACTIVE

### Tests for User Story 4

- [X] T048 [P] [US4] Create unit test `backend/src/test/java/com/demosdd/blacklist/unit/BlacklistServiceDeleteTest.java` (ACTIVE→INACTIVE, idempotent NOT_FOUND on INACTIVE)
- [X] T049 [P] [US4] Create integration test `backend/src/test/java/com/demosdd/blacklist/integration/BlacklistDeleteApiTest.java` MockMvc DELETE (200, 404, 403 viewer)

### Implementation for User Story 4

- [X] T050 [US4] Implement `deleteEntry` in `backend/src/main/java/com/demosdd/blacklist/service/BlacklistService.java` setting INACTIVE with structured delete log event
- [X] T051 [US4] Implement DELETE `/{id}` in `backend/src/main/java/com/demosdd/blacklist/api/BlacklistController.java`
- [X] T052 [P] [US4] Add `deleteBlacklistEntry` to `frontend/src/pages/gov-enterprise-blacklist/api/blacklistApi.ts`
- [X] T053 [US4] Add delete action with Element Plus MessageBox confirm/cancel in `frontend/src/pages/gov-enterprise-blacklist/BlacklistListPage.vue`; hide delete without GOV_BL_WRITE

**Checkpoint**: All four user stories complete

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Frontend tests, full-suite validation, documentation (Principle V/X)

- [ ] T054 [P] Create `frontend/src/pages/gov-enterprise-blacklist/BlacklistFormDialog.spec.ts` Vitest tests for required-field client validation
- [ ] T055 Run full `make test` and fix any failures across `backend/` and `frontend/`
- [ ] T056 Validate all scenarios in `specs/001-gov-enterprise-blacklist/quickstart.md` (curl + UI checklist)
- [ ] T057 [P] Update root `README.md` with Makefile command registry listing all targets (Principle X)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 Setup** → no dependencies
- **Phase 2 Foundational** → depends on Phase 1; **blocks all user stories**
- **Phase 3 US1 (MVP)** → depends on Phase 2
- **Phase 4 US2** → depends on Phase 2; integrates with US1 list page
- **Phase 5 US3** → depends on Phase 2; reuses US2 form dialog
- **Phase 6 US4** → depends on Phase 2; extends US1 list page
- **Phase 7 Polish** → depends on desired user stories complete

### User Story Dependencies

| Story | Depends on | Independent test |
|-------|------------|------------------|
| US1 P1 | Foundational only | List API + page without write |
| US2 P2 | Foundational + US1 list UI | Create via API or dialog |
| US3 P3 | Foundational + US2 dialog | Edit via API or dialog |
| US4 P4 | Foundational + US1 list UI | Delete via API or page |

### Parallel Opportunities

- Phase 1: T004, T005, T006 parallel after T002/T003
- Phase 2: T009–T010, T013–T015, T018–T020, T022–T025 parallel after T007–T008
- Each story: test tasks marked [P] parallel; DTO + frontend API often parallel to service work in next sequential task

---

## Parallel Example: User Story 1

```bash
# Tests in parallel (after T021 exists):
T026: backend/src/test/java/com/demosdd/blacklist/unit/BlacklistServiceListTest.java
T027: backend/src/test/java/com/demosdd/blacklist/integration/BlacklistListApiTest.java

# Frontend parallel after T028–T029:
T030: frontend/src/pages/gov-enterprise-blacklist/api/blacklistApi.ts
# Then T031 BlacklistListPage.vue (depends on T030)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001–T006)
2. Complete Phase 2: Foundational (T007–T025)
3. Complete Phase 3: US1 (T026–T032)
4. **STOP and VALIDATE**: `make test`, quickstart list scenarios
5. Demo/deploy read-only blacklist browser

### Incremental Delivery

1. Setup + Foundational → foundation ready
2. + US1 → MVP list (deploy)
3. + US2 → create
4. + US3 → edit
5. + US4 → logical delete
6. Polish → full quickstart validation

### Suggested MVP Scope

**T001–T032** (37 tasks) delivers US1 end-to-end: backend list API + frontend list page + tests + Makefile.

---

## Notes

- Task IDs T001–T057 sequential; [P] marks safe parallelism
- Do not mock owned repository in integration tests — use H2 (Principle V)
- All write endpoints require CSRF token from Spring Security in integration tests
- Commit after each phase checkpoint
