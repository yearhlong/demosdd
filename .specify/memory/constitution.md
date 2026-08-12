<!--
Sync Impact Report
- Version change: [CONSTITUTION_VERSION] (template placeholder) → 1.0.0
- Modified principles: All — replaced template placeholders with 10 decision-ready principles
- Added sections: Domain Coverage, Review & Compliance
- Removed sections: None (template placeholders replaced)
- Follow-up TODOs: None
-->

# demosdd Constitution

## Core Principles

### I. Do Not Distribute by Default (Distributed Systems)

**Rationale:** Coordination cost scales with round trips and failure modes, not wall-clock
latency. Premature distribution multiplies operational surface area before the problem
domain justifies it.

**Rule:** Vertical scaling and a single deployable unit MUST be the starting point. A new
process, service, or queue MUST NOT be introduced without a written justification tied to
exactly one of: (1) working-set overflow, (2) genuinely independent compute, (3) geographic
latency, or (4) organizational independence. Coordination MUST be measured in round trips,
not milliseconds.

**How To Apply:** Reject PRs that add services, queues, or background workers without a
linked justification document naming the qualifying trigger. In review, count cross-network
calls added by the diff; each new hop MUST map to a stated trigger. Prefer in-process calls
and shared-memory patterns until a quantitative overflow threshold is documented.

### II. Optimize for Deletion, Not Extension (Software Design)

**Rationale:** Abstractions that outlive their problem become deletion blockers. Small,
replaceable modules reduce the cost of being wrong.

**Rule:** A module MUST be small enough that one engineer can delete and rewrite it in one
day. Speculative abstractions MUST be rejected. Code MUST be inlined until duplication hurts,
then extracted. Duplication below three occurrences MUST be preferred over the wrong
abstraction.

**How To Apply:** In review, estimate module rewrite time from the diff footprint. Block PRs
that introduce interfaces, base classes, or plugin frameworks without three concrete call
sites. Flag new abstractions with fewer than three usages as violations unless the PR removes
an existing abstraction.

### III. Make Dependencies Explicit (Software Design)

**Rationale:** Hidden coupling and import-time side effects make behavior non-deterministic
and tests unreliable. Explicit dependencies are the minimum contract for reasoning about code.

**Rule:** Hidden coupling, implicit global state, and import-time side effects MUST NOT be
introduced. Every dependency of a function MUST be visible in its signature or at the top of
its file. Dependency injection MUST be used over singletons.

**How To Apply:** Reject module-level mutable singletons, environment reads outside
constructors/bootstrap, and imports that trigger I/O or mutation. Require constructor or
function parameters for every external collaborator. Flag `import` statements that execute
logic at load time.

### IV. Contract at the Boundary, Not in the Middle (Data Engineering)

**Rationale:** Shared mutable schemas couple producers and consumers across deployment
boundaries. Versioned contracts at boundaries localize change and make incompatibility
detectable.

**Rule:** Every producer/consumer boundary (HTTP, queue, file, database) MUST have a schema
with a version. Semantic reconciliation MUST happen at the boundary, owned by the side that
understands both contexts. Shared mutable schemas MUST NOT be used.

**How To Apply:** Require versioned schema artifacts (OpenAPI, Avro, Protobuf, JSON Schema,
migration files) in PRs that touch boundaries. Reject in-memory structs passed across network
or persistence layers without a version field. Assign ownership of mapping logic to the
consumer or adapter layer named in the PR description.

### V. Test the Transformation, Not the Plumbing (Software Design)

**Rationale:** Mocking owned code hides integration defects. Tests must prove behavior at the
right layer: pure logic in unit tests, I/O and wiring at boundaries.

**Rule:** Unit tests MUST cover pure transformation logic. Integration tests MUST cover
boundaries. Code the project owns MUST NOT be mocked; external systems MUST be mocked or
faked. A green CI without a failing test for the bug just fixed MUST be treated as not green.

**How To Apply:** Reject PRs that mock internal modules owned by this repository. Require a
regression test that fails on the pre-fix commit for every bug fix. Classify each new test as
unit (no I/O) or integration (boundary) in the PR checklist; miscategorized tests are
violations.

### VI. Emit Structured Events, Derive Everything Else (Observability)

**Rationale:** Logs, metrics, and traces are projections of one primitive. Unstructured
output cannot be aggregated, correlated, or queried at scale.

**Rule:** Logs, metrics, and traces MUST be derived from structured events. High-cardinality
fields (user id, request id, tenant id, feature flag state) MUST be present on every event,
not optional. New code MUST NOT emit unstructured log lines.

**How To Apply:** Reject `printf`-style or string-concatenated logging in new code. Require
structured fields on every log/event emission in the diff. Verify request id and tenant id
propagation across async boundaries touched by the PR.

### VII. Recovery Over Prevention (DevOps)

**Rationale:** Failure is inevitable; revert speed limits blast radius more reliably than
prevention alone. Untested rollback is assumed broken.

**Rule:** Every change MUST be revertible in under five minutes without a code change. Risky
paths MUST be gated by feature flags. Migrations MUST follow expand-then-contract. Rollback
MUST be tested as part of the deploy, not assumed.

**How To Apply:** PRs MUST document the rollback procedure and estimated time. Block
destructive migrations without a prior expand phase. Require feature-flag wiring for behavior
changes that cannot be reverted by redeploying the previous artifact alone. Deploy checklists
MUST include a executed rollback drill or link to evidence.

### VIII. Attention Is Finite (Observability)

**Rationale:** Ungoverned alerts and dashboards consume on-call capacity without improving
outcomes. Signals without action are noise.

**Rule:** Every alert MUST correspond to a user-visible symptom and a linked runbook.
Dashboards MUST be saved queries with a stated investigative purpose, not decoration. Signals
that have not produced a useful page in 90 days MUST be deleted.

**How To Apply:** Reject new alerts without a runbook URL and symptom statement. Require
dashboard PRs to name the question each panel answers. Quarterly review MUST remove or
mute alerts with zero actionable pages in 90 days; PRs adding alerts MUST not increase total
count without a corresponding deletion.

### IX. Value Is Realized at the User, Not at Merge (DevOps)

**Rationale:** Merged code that is not deployed, observable, and revertible delivers zero
user value and accumulates inventory risk.

**Rule:** A PR is not done until the change is in the hands of users, observable, and
revertible. "Shipped" means deployed, instrumented, and monitored — not merged.

**How To Apply:** Close criteria for work items MUST include deployment confirmation,
instrumentation verification, and rollback path — not merge alone. Reject "done" status on
tickets where the diff is merged but not deployed. PR templates MUST require links to deploy
evidence and monitoring dashboards for user-facing changes.

### X. Commands Are Discoverable; Local Dev Matches CI (DevOps)

**Rationale:** Undocumented commands and CI-only steps create irreproducible environments and
hide defects until production.

**Rule:** Every repeatable action (build, test, lint, migrate, deploy, seed) MUST be a single
named command listed in one canonical place and runnable with no hidden arguments. The
command a developer runs locally MUST be the command CI runs. CI-only shell steps and
undocumented makefile targets MUST NOT exist. If a new contributor cannot list every command
in 30 seconds, the interface is broken.

**How To Apply:** Maintain a single command registry (README or `package.json` scripts /
Makefile with documented targets). Reject PRs that add CI steps not invocable via the
registry. In review, diff CI config against local entry points; any CI-only command is a
violation. New commands MUST be added to the registry in the same PR.

## Domain Coverage

| Domain | Principles |
| --- | --- |
| Distributed Systems | I. Do Not Distribute by Default |
| Software Design | II. Optimize for Deletion; III. Make Dependencies Explicit; V. Test the Transformation |
| Data Engineering | IV. Contract at the Boundary |
| DevOps | VII. Recovery Over Prevention; IX. Value at the User; X. Commands Discoverable |
| Observability | VI. Emit Structured Events; VIII. Attention Is Finite |

## Review & Compliance

All pull requests MUST be reviewed against the ten Core Principles before merge. Reviewers MUST
cite the principle number and name when requesting changes (e.g., "violates III — hidden
singleton introduced"). Complexity that conflicts with Principle I or II MUST include written
justification in the PR description.

Compliance checks:

1. **Architecture** — Principles I, II, III, IV
2. **Testing** — Principle V
3. **Observability** — Principles VI, VIII
4. **Delivery** — Principles VII, IX, X

No principle may be waived without a documented exception approved in the PR and recorded in
the merge commit message.

## Governance

This constitution supersedes ad-hoc team conventions and informal guidance. All development
practices MUST align with the Core Principles unless an explicit, time-bounded exception is
recorded.

**Amendment procedure:** Propose changes via PR modifying this file. Amendments MUST include
an updated Sync Impact Report comment, version bump per semantic versioning, and reviewer
approval from at least one maintainer.

**Versioning policy:**

- MAJOR — Backward-incompatible removal or redefinition of a principle
- MINOR — New principle or materially expanded guidance
- PATCH — Clarifications, wording, typo fixes without semantic change

**Compliance review:** Every PR checklist MUST confirm principle compliance or list
exceptions. Quarterly audits MUST sample merged PRs for violation patterns and update
reviewer guidance accordingly.

**Version**: 1.0.0 | **Ratified**: 2026-08-12 | **Last Amended**: 2026-08-12
