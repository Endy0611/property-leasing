# Property Leasing Management: Master Prompt

Single source of truth for Claude Code. Do not read it whole: use the section map in `.agents/project.md`. Names here (tables, classes, routes) are the names used everywhere: docs, database, API, UI.

## 1. Goal and deliverables

Database System course, Project 07. Go from the business scenario to a working CRUD application over the whole database, with login and role-based access control (RBAC).

| # | Deliverable | Weight | Where |
|---|---|---|---|
| 1 | Requirements and data dictionary: entities, attributes, primary keys, assumptions | 15% | `docs/01-data-dictionary.md` |
| 2 | ER diagram with min/max cardinalities, every many-to-many resolved | 30% | `docs/02-er-diagram.md` (Mermaid + exported image) |
| 3 | Relational model (relations, PKs, FKs) and class diagram | 25% | `docs/03-relational-model.md`, `docs/04-class-diagram.md` |
| 4 | CRUD application: source, DB setup script, run instructions | 30% | both app folders, `README.md` |
| 5 | Test evidence: create/read/update/delete and business-rule validation | (in 4) | `docs/05-test-report.md` + screenshots |

Quality bar: labeled diagrams, readable at normal size, consistent names across docs, DB, API and UI, external code or resources cited in `README.md`.

## 2. Business rules

- BR-1 An owner owns many properties. Each property has exactly one owner.
- BR-2 A tenant can sign leases for different properties over time. A lease belongs to one tenant, one property and one agent.
- BR-3 **A property must not have overlapping ACTIVE leases.** Date ranges are inclusive. A lease starting the day after another ends is allowed.
- BR-4 A lease records start date, end date (end after start), monthly rent (> 0), deposit (>= 0) and status.
- BR-5 Lease status: `DRAFT`, `ACTIVE`, `EXPIRED`, `TERMINATED`, `CANCELLED`. Allowed moves: DRAFT to ACTIVE or CANCELLED; ACTIVE to EXPIRED or TERMINATED. Nothing leaves a final state.
- BR-6 A payment belongs to one lease and is allowed only on an ACTIVE lease. Amount > 0. It records payment date, the month it pays for, and method.
- BR-7 Unique identifiers: property code, lease number, payment number, user email, tenant/owner/agent email where given.
- BR-8 A record that is referenced cannot be deleted (409 with a clear message). No cascade deletes on business data.
- BR-9 A property shows `LEASED` while it has an ACTIVE lease covering today, otherwise `AVAILABLE` or `MAINTENANCE` (set by hand).

## 3. Domain model (draft: confirm in P1)

Assumptions to state in the data dictionary: one owner per property; one agent per lease; rent is stored per lease, not per property; money in USD with two decimals; no soft delete.

| Entity (table) | Key attributes | PK | FKs |
|---|---|---|---|
| `property_type` | name (unique), description | id | |
| `owner` | full_name, email, phone, address | id | |
| `agent` | full_name, email, phone, license_no | id | |
| `tenant` | full_name, email, phone, national_id | id | |
| `property` | code (unique), title, address, city, bedrooms, bathrooms, area_sqm, status | id | property_type_id, owner_id |
| `lease` | lease_no (unique), start_date, end_date, monthly_rent, deposit, status | id | property_id, tenant_id, agent_id |
| `payment` | payment_no (unique), payment_date, period_month, amount, method, note | id | lease_id |
| `app_user` | email (unique), password_hash, full_name, enabled | id | agent_id (optional link) |
| `role` | name (unique) | id | |
| `permission` | code (unique, `RESOURCE:ACTION`) | id | |
| `user_role` | associative: app_user M:N role | (user_id, role_id) | both |
| `role_permission` | associative: role M:N permission | (role_id, permission_id) | both |

Relationships (min..max, read "left side has"): owner 1..1 to 0..N property; property_type 1..1 to 0..N property; property 1..1 to 0..N lease; tenant 1..1 to 0..N lease; agent 1..1 to 0..N lease; lease 1..1 to 0..N payment. Many-to-many resolved: tenant and property through `lease` (which carries dates, rent, deposit, status); user and role through `user_role`; role and permission through `role_permission`.

Primary keys: `BIGINT` identity. Business numbers (`lease_no` and so on) are separate unique columns.

## 4. Tech stack

- Backend: Java 25, Spring Boot (current stable), Gradle, Spring Web, Spring Data JPA, Spring Security, Validation, Lombok, PostgreSQL driver, springdoc-openapi (Swagger), Flyway.
- Config: YAML. `application.yml` (common, sets active profile), `application-dev.yml`, `application-prod.yml`. Secrets come from environment variables, never from the repo.
- Database: PostgreSQL in Docker Compose for dev. Extension `btree_gist` for the lease overlap constraint.
- Frontend: Next.js App Router, TypeScript, Tailwind CSS, Zustand for client state, zod for form validation.
- Auth: JWT. The Next.js server sets it as an `httpOnly` cookie. Details in section 7.

## 5. Backend architecture

Base package `com.endy.leasing`. MVC pattern, these folders and no others unless a card needs one:

```
config/       SecurityConfig, SwaggerConfig, CorsConfig, JpaAuditingConfig
constraint/   custom validators (for example @ValidLeaseDates)
controller/   one per resource, HTTP only
exception/    GlobalExceptionHandler, NotFoundException, ConflictException, BusinessRuleException
model/
  entity/     JPA entities
  dto/
    request/  input records with validation annotations
    response/ output records, ApiResponse<T>, PageResponse<T>
repository/   Spring Data interfaces, one per entity
service/      interfaces
  impl/       implementations, @Transactional lives here
utils/        mappers, small helpers
```

Rules:
- Controller: HTTP, `@Valid`, status codes, Swagger annotations. No logic, no repository, no `@Transactional`.
- Service: business rules, record-level permission scope, transaction. Read-only transactions for reads.
- Entities never leave the service. Controllers take request DTOs and return response DTOs.
- Lombok on entities and DTOs: `@Getter @Setter @Builder`, no `@Data` on entities. DTOs may be Java records.
- Lazy associations, fetch what a use case needs (`@EntityGraph` or fetch join). No N+1, no unbounded lists: every list endpoint is paged.
- The overlap rule lives in `LeaseServiceImpl` and is backed by the database (section 9).
- No remote call inside a transaction.

## 6. Frontend architecture

```
src/
  app/            routes, server components by default
    login/page.tsx
    (dashboard)/layout.tsx          sidebar, auth guard
    (dashboard)/<resource>/page.tsx, loading.tsx, error.tsx, [id]/page.tsx
  components/
    ui/           buttons, inputs, modal, table
    shared/       DataTable, ConfirmDialog, PageHeader, PermissionGate
    features/     property/, lease/, payment/ ... (forms, tables, cards)
  hooks/          useAuth, usePermission, useDebounce
  store/          Zustand: auth user and permissions, UI state
  action/         "use server" functions: validate, call service, set cookies, revalidate
  service/        raw fetch to the API, one file per resource, one shared fetch client
  types/          TypeScript types that mirror the backend DTOs
  lib/            constants, zod schemas
```

Flow, always in this direction: **page → components → action → service → API.** A component never calls `service/` directly. A page never calls `fetch`.
- Pages are server components. Wrap data-heavy parts in `<Suspense>` with a skeleton. Each route has `loading.tsx` and `error.tsx`.
- Forms: client component, zod validation, call an action, show field errors from the API error body.
- Every list screen has loading, empty, error and no-permission states. Buttons the user may not use are hidden by `PermissionGate`, but the API is what enforces it.
- Money and dates are formatted from API values. No money arithmetic in the browser.

## 7. Auth and RBAC

- Login: `POST /api/v1/auth/login` returns a JWT (access token, short life). The Next.js login action stores it in an `httpOnly`, `secure`, `sameSite=lax` cookie. The `service/` fetch client sends it as a `Bearer` header from the server. The route guard (`middleware.ts`, or `proxy.ts` on Next 16) redirects to `/login` when the cookie is missing.
- Passwords: BCrypt. Never log or return a hash.
- Draft roles (confirm in P1): `ADMIN` (everything, plus users, roles, permissions), `MANAGER` (CRUD all core data, no user management), `AGENT` (create and edit tenants, leases and payments **for own leases only**, read properties and owners), `VIEWER` (read only).
- Permissions are rows (`PROPERTY:READ`, `LEASE:CREATE`, `PAYMENT:DELETE`...), assigned to roles in `role_permission`. The admin screen edits user roles and role permissions, so nothing is hard-coded per role.
- Enforce on the server in two places: method security (`@PreAuthorize("hasAuthority('LEASE:CREATE')")`) and record scope in the service (an AGENT sees only leases where `agent_id` is theirs; not allowed means 404).
- Seed one user per role in a dev-only migration or runner. Never seed default passwords in the `prod` profile.

## 8. API conventions

- Base path `/api/v1`. Plural nouns: `/properties`, `/property-types`, `/owners`, `/tenants`, `/agents`, `/leases`, `/payments`, `/users`, `/roles`, `/permissions`, `/auth`.
- CRUD: `POST` create (201), `GET` one and list (paged: `page`, `size`, `sort`, plus simple filters), `PUT` update, `DELETE` (204).
- Success body `ApiResponse<T>`: `success`, `message`, `data`, `timestamp`. Lists use `PageResponse<T>`.
- Error body: `success=false`, `code`, `message`, `fieldErrors[]`, `timestamp`. Codes: 400 validation, 401 no or bad token, 403 no permission, 404 not found (or not visible), 409 conflict (duplicate, overlap, referenced record), 422 business rule.
- Swagger UI at `/swagger-ui.html`, open in `dev`, protected or off in `prod`.

## 9. Database and migrations

- Flyway only. Files `V<n>__<what>.sql` in `src/main/resources/db/migration`. An applied migration is never edited: add the next number. `ddl-auto: validate` in both profiles.
- snake_case names, `BIGINT GENERATED ALWAYS AS IDENTITY` keys, `NOT NULL` by default, `CHECK` constraints for rent > 0, deposit >= 0, end_date > start_date, amounts > 0, status values.
- Foreign keys `ON DELETE RESTRICT`. Index every FK and every filter column.
- Overlap rule in the database:
  `EXCLUDE USING gist (property_id WITH =, daterange(start_date, end_date, '[]') WITH &&) WHERE (status = 'ACTIVE')` (needs `CREATE EXTENSION btree_gist`). The service checks first and returns a friendly 409; the constraint catches the race.
- Seed data (a separate dev-only migration folder or runner): enough rows for every CRUD action, and these edge cases: an overlapping lease rejected, a lease starting the day after another ends accepted, a payment on a terminated lease rejected, deleting an owner who has properties blocked.
- `docs/setup.sql` (or the Flyway files) is the submitted database setup script.

## 10. Testing and evidence

- Backend: Testcontainers PostgreSQL for repositories, constraints and the overlap rule (never H2). Service unit tests for rules and status moves. Controller tests (MockMvc) for status codes, validation, 401, 403 and record scope.
- Every business rule BR-1 to BR-9 has at least one test that fails if the rule breaks.
- Frontend: type-check, lint, build must pass. Test form validation and one happy path per resource if time allows.
- Evidence: `docs/05-test-report.md`: a table of CRUD operation, resource, expected, actual, screenshot path, plus the rule checks. Screenshots in `docs/evidence/`. A person takes the screenshots.

## 11. Diagrams and docs

- Diagrams are Mermaid (`erDiagram`, `classDiagram`) in the markdown files, exported to PNG or SVG in `docs/img/` for the submission. Use the same names as the tables and classes.
- The ER diagram shows min/max cardinality on every relationship and the associative entities with their own attributes.
- The class diagram matches the entity classes in `model/entity` (attributes, types, associations, multiplicity).

## 12. Phases

| Phase | Result | Main agent |
|---|---|---|
| P0 | Both apps scaffolded, `dev`/`prod` profiles, Docker Compose, `.env.example`, Swagger opens | backend-developer, frontend-developer |
| P1 | Data dictionary, assumptions and ER diagram approved by the owner | architect |
| P2 | Relational model and class diagram | architect |
| P3 | Migrations, entities, repositories, security, JWT login, roles and permissions seeded | backend-developer |
| P4 | CRUD for each resource in the order: property-type, owner, agent, tenant, property, lease, payment, then users/roles/permissions | backend-developer |
| P5 | UI per resource, login, route guard, admin screens | frontend-developer |
| P6 | Tests green, test report and screenshots, README, submission folder checked | test-engineer, code-reviewer |

Work one card at a time. Build a resource end to end (migration, API, tests, then UI) before starting the next, so there is always something that runs.

## 13. Definition of done

A card is done when its checks ran and passed, no test was skipped or loosened, no TODO or debug print is left, names match the docs, and the card's handoff is on the board. Not run means `PARTIAL`. For code cards: the build command of that app passes.

## 14. Open decisions (owner)

1. Spring Boot "version 25": assumed to mean Java 25 with the current stable Spring Boot. Confirm.
2. Roles and the exact permission list (draft in section 7).
3. One owner per property (assumed) or co-owners.
4. Currency: USD only (assumed) or USD and KHR.
5. UI kit beyond Tailwind (shadcn/ui or none).

**Resolved (autonomous run, see `docs/01-data-dictionary.md` section 5):** 1 Java 25 + Spring Boot 4.2.1. 2 Roles and 40 permissions as in the dictionary. 3 One owner per property. 4 USD only. 5 Tailwind only.
