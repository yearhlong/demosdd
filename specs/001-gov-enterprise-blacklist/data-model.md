# Data Model: 政企黑名单管理

**Feature**: 001-gov-enterprise-blacklist | **Date**: 2026-08-12

## Entity: BlacklistEntry

JPA entity mapped to table `gov_enterprise_blacklist`.

| Field | Column | Type | Constraints | Notes |
|-------|--------|------|-------------|-------|
| id | id | BIGINT | PK, auto-increment | Surrogate key |
| brNumber | br_number | VARCHAR(20) | NOT NULL | Immutable after create |
| blacklistType | blacklist_type | VARCHAR(32) | NOT NULL | Enum code (see below) |
| reason | reason | VARCHAR(500) | NOT NULL | |
| remark | remark | VARCHAR(1000) | NULL | Optional |
| status | status | VARCHAR(16) | NOT NULL | ACTIVE or INACTIVE |
| operator | operator | VARCHAR(64) | NOT NULL | From SecurityContext |
| operatedAt | operated_at | TIMESTAMP | NOT NULL | Updated on each write |
| createdAt | created_at | TIMESTAMP | NOT NULL | Set on insert |
| updatedAt | updated_at | TIMESTAMP | NOT NULL | Set on insert/update |
| version | version | BIGINT | NOT NULL, default 0 | Optimistic lock |

### Indexes

- `idx_blacklist_status` on `(status)` — list queries filter ACTIVE only
- `idx_blacklist_br_number` on `(br_number)` — search by BR
- `uk_blacklist_active_br_type` UNIQUE on `(br_number, blacklist_type)` WHERE `status = 'ACTIVE'`
  — enforced at DB level (H2: partial unique via application + unique constraint on active
  records; migration uses composite unique index with status in check)

> **Note**: H2 does not support partial unique indexes. v1 enforces uniqueness in
> `BlacklistService` before insert; DB composite unique on `(br_number, blacklist_type,
> status)` prevents duplicate ACTIVE rows when status is part of key. Application rejects
> duplicate ACTIVE combinations.

## Enum: BlacklistType

| Code | Display (zh) |
|------|----------------|
| ARREARS_MALICIOUS | 恶意欠费 |
| COMPLAINT | 投诉 |
| FRAUD | 欺诈 |
| OTHER | 其他 |

Stored as VARCHAR code in DB; displayed label resolved in API response and frontend.

## Enum: RecordStatus

| Code | Meaning |
|------|---------|
| ACTIVE | Valid record; visible in list |
| INACTIVE | Logically deleted; hidden from list; retained for audit |

## State Transitions

```text
[CREATE] ──► ACTIVE
ACTIVE ──[UPDATE]──► ACTIVE  (fields: blacklistType, reason, remark; brNumber unchanged)
ACTIVE ──[DELETE/logical]──► INACTIVE
INACTIVE ── (no transitions in v1; no restore UI)
```

## Validation Rules

| Rule | Layer | Error |
|------|-------|-------|
| brNumber non-empty, 8–20 chars, alphanumeric/hyphen | BrNumberValidator | VALIDATION_ERROR |
| blacklistType required, valid enum | Service + Bean Validation | VALIDATION_ERROR |
| reason non-empty, max 500 | Bean Validation | VALIDATION_ERROR |
| remark max 1000 | Bean Validation | VALIDATION_ERROR |
| No duplicate (brNumber + blacklistType) where status=ACTIVE | Service | DUPLICATE_ENTRY |
| Update/delete only ACTIVE records | Service | NOT_FOUND |
| brNumber immutable on update | Service (ignore/reject client value) | VALIDATION_ERROR if changed |
| version mismatch on update | JPA OptimisticLock | CONFLICT |

## Relationships

None in v1. BlacklistEntry is standalone; no FK to customer master data (BR validation is
rule-based, not relational).

## Flyway Migration (v1)

**File**: `V1__create_gov_enterprise_blacklist.sql`

- Create table with columns above
- Create indexes on `status`, `br_number`
- Seed: none (empty table)

## Audit Fields

- `operator` and `operatedAt` set by service on every successful create, update, logical delete
- Structured log event emitted in parallel (see plan.md Principle VI)
