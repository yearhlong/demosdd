# Quickstart: 政企黑名单管理

**Feature**: 001-gov-enterprise-blacklist | **Date**: 2026-08-12

Validation guide for local development. See [data-model.md](./data-model.md) and
[contracts/openapi.yaml](./contracts/openapi.yaml) for details.

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 20+ and npm
- Git

## One-Time Setup

```bash
# From repository root (demosdd)
cd backend && mvn -q dependency:resolve
cd ../frontend && npm ci
cd ..
```

## Commands (Makefile — local = CI)

| Command | Action |
|---------|--------|
| `make backend-test` | Run backend unit + integration tests |
| `make frontend-test` | Run frontend unit tests |
| `make test` | Run backend then frontend tests |
| `make backend-run` | Start Spring Boot on :8080 |
| `make frontend-dev` | Start Vite dev server (proxies /api → :8080) |

## Dev Users (v1 in-memory)

| Username | Password | Roles |
|----------|----------|-------|
| viewer | viewer | GOV_BL_VIEW |
| operator | operator | GOV_BL_VIEW, GOV_BL_WRITE |

## API Validation (curl)

Start backend: `make backend-run`

### 1. List (viewer)

```bash
curl -s -u viewer:viewer \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist?page=0&size=20" | jq .
```

**Expected**: `success: true`, empty or populated `data.content` array; only ACTIVE records.

### 2. Create (operator)

```bash
curl -s -u operator:operator -X POST \
  -H "Content-Type: application/json" \
  -d '{"brNumber":"12345678","blacklistType":"COMPLAINT","reason":"Repeated billing dispute","remark":"v1 test"}' \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist" | jq .
```

**Expected**: `success: true`, `data.brNumber` = `12345678`, `data.status` = `ACTIVE`,
`data.operator` = `operator`.

### 3. Duplicate create (operator) — expect 409

```bash
curl -s -u operator:operator -X POST \
  -H "Content-Type: application/json" \
  -d '{"brNumber":"12345678","blacklistType":"COMPLAINT","reason":"Duplicate attempt"}' \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist" | jq .
```

**Expected**: `success: false`, `error.code` = `DUPLICATE_ENTRY`.

### 4. Update (operator)

Use `id` and `version` from create response:

```bash
curl -s -u operator:operator -X PUT \
  -H "Content-Type: application/json" \
  -d '{"blacklistType":"FRAUD","reason":"Updated reason","version":0}' \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist/{id}" | jq .
```

**Expected**: `success: true`, updated `blacklistType` and `operatedAt`.

### 5. Logical delete (operator)

```bash
curl -s -u operator:operator -X DELETE \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist/{id}" | jq .
```

**Expected**: `success: true`; subsequent list omits the record.

### 6. Forbidden write (viewer)

```bash
curl -s -u viewer:viewer -X POST \
  -H "Content-Type: application/json" \
  -d '{"brNumber":"87654321","blacklistType":"OTHER","reason":"Should fail"}' \
  "http://localhost:8080/api/v1/gov-enterprise-blacklist" | jq .
```

**Expected**: HTTP 403, `error.code` = `FORBIDDEN`.

## UI Validation

1. `make backend-run` (terminal 1)
2. `make frontend-dev` (terminal 2)
3. Open `http://localhost:5173/gov-enterprise-blacklist`
4. Log in as `operator` / `operator`

| Scenario | Steps | Expected |
|----------|-------|----------|
| P1 List | Open page | Table shows columns; search/filter/sort/pagination work |
| P2 Create | Click 新增, fill form, submit | Success toast; row appears |
| P2 Validation | Submit empty required fields | Field errors; no API success |
| P3 Edit | Edit row; BR field disabled | Save updates type/reason/remark |
| P4 Delete | Delete → confirm | Row disappears; cancel keeps row |
| Auth | Log in as viewer | No create/edit/delete buttons |

## Test Suite

```bash
make test
```

**Expected**: All backend and frontend tests pass.

## Rollback (Principle VII)

1. Redeploy previous application JAR (no code change required)
2. Flyway v1 migration is additive only; rollback does not require DB downgrade for v1
3. Estimated rollback time: < 5 minutes (redeploy + health check)

## OpenAPI

Interactive docs (when backend running): `http://localhost:8080/swagger-ui.html`

Spec file: [contracts/openapi.yaml](./contracts/openapi.yaml)

## Next Step

Run `/speckit-tasks` to generate implementation task list from this plan.
