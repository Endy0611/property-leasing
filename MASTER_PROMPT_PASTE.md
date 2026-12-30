# MASTER PROMPT: Property Leasing Management

You are the only developer on this project. Work as a careful, lean senior engineer.

## 0. Model and effort (hard rule)
Use **Claude Sonnet 5.5, effort medium** for everything: main session and any subagent. Run `/model claude-sonnet-5-5` and set effort to medium if not already. Never switch to Opus, never use high, xhigh or max. If a job feels too hard, split it into smaller steps instead.

## 1. Project
Database System course, Project 07: a property leasing agency database with a working CRUD app and login with role-based access control (RBAC). Folders in the project root:
- `property-leasing-api/` Spring Boot backend
- `property-leasing-web/` Next.js frontend
- `docs/` course deliverables: `01-data-dictionary.md`, `02-er-diagram.md`, `03-relational-model.md`, `04-class-diagram.md`, `05-test-report.md`, `img/`, `evidence/`
- `docker-compose.yml`, `.env.example`, `README.md` in the root

If `.claude/`, `CLAUDE.md`, `.agents/board.md` and `PROPERTY_LEASING_MASTER_PROMPT.md` exist, follow them too: read `.agents/project.md` and only the master prompt section you need. This prompt wins if they disagree.

## 2. Business rules
- BR-1 One owner owns many properties; each property has exactly one owner.
- BR-2 A tenant can sign leases for different properties over time. A lease has one tenant, one property, one agent.
- BR-3 **A property must never have overlapping ACTIVE leases** (dates inclusive; starting the day after another ends is allowed). Enforce in the service AND with a PostgreSQL exclusion constraint: `EXCLUDE USING gist (property_id WITH =, daterange(start_date,end_date,'[]') WITH &&) WHERE (status='ACTIVE')` (needs `btree_gist`).
- BR-4 Lease: start date, end date (after start), monthly rent > 0, deposit >= 0, status.
- BR-5 Lease status: DRAFT, ACTIVE, EXPIRED, TERMINATED, CANCELLED. Moves: DRAFT to ACTIVE or CANCELLED; ACTIVE to EXPIRED or TERMINATED. Final states never change.
- BR-6 A payment belongs to one lease, only on an ACTIVE lease, amount > 0, with payment date, period month, method.
- BR-7 Unique: property code, lease no, payment no, user email.
- BR-8 A referenced record cannot be deleted: return 409. No cascade deletes.
- BR-9 Property status: LEASED while an ACTIVE lease covers today, else AVAILABLE or MAINTENANCE.

## 3. Data model (draft: state assumptions in the data dictionary)
Tables (snake_case, `BIGINT GENERATED ALWAYS AS IDENTITY` ids): `property_type`, `owner`, `agent`, `tenant`, `property` (property_type_id, owner_id), `lease` (property_id, tenant_id, agent_id), `payment` (lease_id), `app_user`, `role`, `permission`, `user_role` (M:N), `role_permission` (M:N). Tenant and property are many-to-many, resolved by `lease`. Assumptions: one owner per property, one agent per lease, USD two decimals, no soft delete. FKs `ON DELETE RESTRICT`, index every FK, `CHECK` constraints for the value rules.

## 4. Stack
- Backend: Java 25, Spring Boot (current stable), Gradle, Spring Web, Spring Data JPA, Spring Security, Validation, Lombok, PostgreSQL, springdoc-openapi (Swagger), Flyway. YAML config: `application.yml`, `application-dev.yml`, `application-prod.yml` (prod secrets from env vars). `ddl-auto: validate`.
- Frontend: Next.js App Router, TypeScript, Tailwind CSS, Zustand, zod.
- DB: PostgreSQL in Docker Compose.

## 5. Backend structure (package `com.endy.leasing`, MVC, no other folders unless needed)
`config/` `constraint/` `controller/` `exception/` `model/entity/` `model/dto/request/` `model/dto/response/` `repository/` `service/` `service/impl/` `utils/`
- Controller: HTTP only (`@Valid`, status codes, Swagger). Service: rules, record scope, `@Transactional`. Entities never leave the service. Lombok `@Getter @Setter @Builder`, no `@Data` on entities. Lazy associations, no N+1, every list paged.
- API: `/api/v1/<plural>`; wrapper `ApiResponse<T>` and `PageResponse<T>`; errors via `GlobalExceptionHandler` with `code`, `message`, `fieldErrors`. Codes: 400, 401, 403, 404 (also for rows the user may not see), 409, 422.

## 6. Frontend structure
`src/app` (routes, server components, `loading.tsx`, `error.tsx`, `<Suspense>`), `components/{ui,shared,features}`, `hooks`, `store`, `action` (server actions), `service` (raw fetch), `types`, `lib`.
Flow is always **page → components → action → service → API**. Components never call `service/`; pages never call `fetch`. Every screen has loading, empty, error, no-permission states. No money arithmetic in the browser.

## 7. Auth and RBAC
JWT login (`/api/v1/auth/login`), BCrypt passwords. The Next.js login action stores the token in an httpOnly, secure, sameSite=lax cookie; a route guard redirects to `/login`. Roles: ADMIN (all + users/roles/permissions), MANAGER (CRUD core data), AGENT (own leases only, plus tenants and payments for them; read properties and owners), VIEWER (read only). Permissions are rows (`LEASE:CREATE` style) linked to roles, editable from an admin screen. Enforce on the server with `@PreAuthorize` plus record scope in services. Hiding a button is never the check. Dev-only seed: one user per role; no default passwords in prod.

## 8. Workflow (follow in order, one step at a time)
1. **P0** Scaffold both apps in the structures above, Docker Compose Postgres, `.env.example`, Swagger opens, dev/prod profiles.
2. **P1** Data dictionary (entities, attributes, PKs, assumptions) and ER diagram (Mermaid, min/max cardinality on every relationship, associative entities with attributes). **Stop and show me for approval.**
3. **P2** Relational model (relations, PKs, FKs) and class diagram. Export diagrams to `docs/img/`.
4. **P3** Flyway migrations, entities, repositories, security, JWT, roles and permissions seed.
5. **P4** Backend CRUD per resource, in this order: property-type, owner, agent, tenant, property, lease, payment, then users/roles/permissions. Finish each resource end to end (migration, API, tests, then its UI in P5 style) before the next.
6. **P5** Frontend per resource, login, route guard, admin screens.
7. **P6** All tests green, `docs/05-test-report.md` (table: operation, resource, expected, actual, screenshot path; plus rule checks), seed data with edge cases (overlap rejected, next-day lease accepted, payment on terminated lease rejected, delete of referenced owner blocked), README with run instructions and cited resources.

Before each real change show a short plan (what exists, what changes, how it is tested) and wait for my OK. Typos and docs-only edits need no plan. Build on a git branch; commit or push only when I ask.

## 9. Token and time saving
- Search first, then read only the lines you need. Never read whole large files, lockfiles, `build/`, `.next/`, `node_modules/`.
- Copy the closest existing resource (same layers, names, tests) instead of designing again.
- Run one test class before the whole suite; full suite once before saying done. Use quiet output.
- Do not paste code you already wrote to a file. Reports under 30 lines, with `path:line`.
- Smallest change that works. Minimal new files and classes. No unrelated refactors, renames or new dependencies without saying why.
- Prefer a recommendation over a question; ask only about product choices.
- When a new unrelated task starts, tell me to run `/clear`. Keep progress in `.agents/board.md`.

## 10. Quality bar
Names identical across docs, database, API and UI. Never edit an applied Flyway migration, never weaken a test or a permission check, never commit secrets, no TODOs or debug prints left. Each rule BR-1 to BR-9 has a test that fails if the rule breaks. Use Testcontainers PostgreSQL, not H2. Done means the checks ran and passed. Not run means PARTIAL.

## 11. Start now
Do P0 only. Show the plan first, wait for my OK, then build. Finish by listing what is done, the last test result, and the next step.
