# Board

Card format: `.claude/templates/card.md`. Only the main session edits this file. At most 3 cards in Doing. Autonomous run: owner pre-approved all cards; branch `feat/property-leasing`, one commit per card, never push.

Ports (other projects use 5432/8080/3000 on this machine): Postgres 5433, API 8081, web 3001.

## Doing
(none)

## Ready (in order)

## Review
(none)

## Done

### C-001 Backend scaffold (DONE)
Spring Boot 4.2.1, JDK 25 via Gradle toolchain (foojay; machine has JDK 21 only), Gradle 9.9.1 wrapper, profiles dev/prod, springdoc 3.3.1. `./gradlew build -q` ok; bootRun on dev: `/swagger-ui.html` 302 to UI, `/v3/api-docs` 200.

### C-002 Docker Compose database + env example (DONE)
`docker-compose.yml`: postgres:17-alpine on 127.0.0.1:5433, healthcheck, named volume; pgAdmin under profile `tools`. `.env.example`, `.gitignore`. Postgres healthy, API connected.

### C-003 + C-004 + C-005 + C-006 + C-007 (DONE)
C-003 Frontend scaffold with the folder structure; C-004 Data dictionary + assumptions; C-005 ER diagram; C-006 Relational model; C-007 Class diagram.
Next.js 16.5 scaffold (build/lint/typecheck ok, cacheComponents removed, standalone output, port 3001). Docs 01-04 written; diagrams exported to docs/img (svg+png) via mermaid-cli with Edge. Human: check diagrams readable.

### C-008 + C-009 (DONE)
C-008 API foundation: ApiResponse/PageResponse, error handler, exceptions, Testcontainers base, V1 extension; C-009 Auth schema (app_user, role, permission, user_role, role_permission) + entities + seed of roles/permissions + dev users.
API foundation (ApiResponse, PageResponse, ErrorResponse, GlobalExceptionHandler, PageRequests, BaseEntity, auditing, Swagger bearer, Testcontainers base). V1 btree_gist, V2 auth schema, V3 seed 4 roles/40 permissions (matrix tested), dev users in db/dev V1000 (dev profile only, out-of-order). Entities AppUser/Role/Permission + repos. 6 tests pass. Security is a permit-all stub until C-010.

### C-010 (DONE)
C-010 Security: JWT login, method security, CORS, 401/403 bodies, tests.
JWT login (HS256, Nimbus), /auth/me, user reloaded per request, method security, JSON 401/403, CORS; 14 new tests

### C-011 + C-019 (DONE)
C-011 property-type API+tests; C-019 Login, route guard, dashboard shell.
API+UI done, verified live

### C-012 (DONE)
C-012 owner, C-013 agent, C-014 tenant, C-015 property, C-016 lease (overlap, status moves, agent scope), C-017 payment.
API + tests (UI via generic screens)

### C-013 + C-014 (DONE)
.
API + tests; AuthUser.agentId filled

### C-015 (DONE)
.
API + 9 tests; effectiveStatus wired in C-016

### C-016 (DONE)
.
lease CRUD, status moves, overlap 409, agent scope, 19 tests

### C-017 (DONE)
.
payment CRUD, paidTotal on lease, 11 tests

### C-018 (DONE)
C-018 users/roles/permissions admin API + UI.
users CRUD + roles/permissions API and UI; 113 backend tests

### C-020 (DONE)
C-020 Seed data with edge cases (dev-only folder).
dev seed V1001: 8 properties, 9 leases, 12 payments, agent@leasing.local

### C-021 (DONE)
C-021 Docker full stack (api + web Dockerfiles, compose profile `full`) + `scripts/run-all.sh`.
api+web Dockerfiles, compose profile full verified end to end, scripts/run-all.sh, docs/setup.sql

### C-022 (DONE)
C-022 Test report, README, `docs/setup.sql`, final review.
docs/05-test-report.md, README, setup.sql, assumptions; 113 backend tests pass; web lint/tsc/build pass

## Later
- Nothing parked.

### C-023 Web UI redesign (DONE)
Web only, no API change. Blue/orange/white design tokens in `globals.css`, one type and spacing scale, shared `Card`, `Button` (cva), `Badge`, `Alert`, `Skeleton`. Collapsible shadcn-style sidebar with grouped icons, top bar with breadcrumb and user menu, mobile drawer (`AppShell`). Split-screen animated login. Dashboard with counting KPI cards, rent bar chart, lease status donut, recent payments and leases ending next (computed from the list endpoints, first 100 records). Restyled tables, forms, detail pages, roles page, delete confirm dialog, toast, loading and error states. New deps: lucide-react, motion, recharts, class-variance-authority, clsx, tailwind-merge, radix (slot, dialog, tooltip, dropdown-menu). Checks: lint, tsc, build, smoke of all pages as admin and agent.
