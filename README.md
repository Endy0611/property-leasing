# Property Leasing Management

Database System course, Project 07. A property leasing agency: properties, owners, tenants, agents, leases and rent payments, with login and role-based access control.

| Part | Folder | Stack |
|---|---|---|
| API | `property-leasing-api/` | Java 25, Spring Boot 4, Gradle, PostgreSQL 17, Flyway, Spring Data JPA, Swagger |
| Web | `property-leasing-web/` | Next.js (App Router), TypeScript, Tailwind |
| Docs | `docs/` | data dictionary, ER diagram, relational model, class diagram, test report, `setup.sql` |

## Run it

Requirements: Docker Desktop. For the host mode also JDK 21+ (Gradle fetches Java 25) and Node 22+.

Ports on purpose avoid the usual ones: **database 5433, API 8081, web 3001**.

```bash
cp .env.example .env          # optional; every value has a dev default

scripts/run-all.sh            # database in Docker, API and web on this machine (Ctrl+C stops API and web)
scripts/run-all.sh --docker   # everything in containers (docker compose --profile full)
scripts/run-all.sh --down     # stop the containers (data is kept in the volume)
```

On Windows `cmd` or PowerShell use `scripts\run-all.cmd --docker` (it calls Git Bash), or skip the script: `docker compose --profile full up -d --build`.

Or by hand:

```bash
docker compose up -d postgres                              # database only
cd property-leasing-api && ./gradlew bootRun               # http://localhost:8081
cd property-leasing-web && npm ci && npm run dev           # http://localhost:3001
docker compose --profile tools up -d                       # optional pgAdmin on http://localhost:5050
```

- Web: http://localhost:3001
- API docs (dev profile only): http://localhost:8081/swagger-ui.html
- Fresh database without the API: `psql -U leasing -d leasing -f docs/setup.sql` (schema, roles and permissions, property types)

### Dev logins (profile `dev` only, never in prod)

| Email | Password | Role | Can |
|---|---|---|---|
| admin@leasing.local | Admin#2026 | ADMIN | everything, including users and role permissions |
| manager@leasing.local | Manager#2026 | MANAGER | all lease data, no user or role admin |
| agent@leasing.local | Agent#2026 | AGENT | own leases and payments (linked to agent "Sokha Chan") |
| viewer@leasing.local | Viewer#2026 | VIEWER | read only |

The dev profile also loads sample data (8 properties, 9 leases, 12 payments) with edge cases: adjacent leases, an expired and a terminated lease, a draft that overlaps an active one, a property under maintenance, a partly paid month.

## Tests and checks

```bash
cd property-leasing-api && ./gradlew test          # needs Docker: Testcontainers starts PostgreSQL
cd property-leasing-web && npm run lint && npx tsc --noEmit && npm run build
```

Results and the business-rule map are in `docs/05-test-report.md`.

## Configuration

Environment variables (see `.env.example`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRES_MINUTES`, `CORS_ALLOWED_ORIGINS`, `API_BASE_URL` (web to API), `COOKIE_SECURE` (set `true` behind HTTPS). The `prod` profile has no defaults: it refuses to start without them. Never commit `.env`.

## Business rules (short)

One owner per property. At most one ACTIVE lease per property on any date (database exclusion constraint). Lease status moves DRAFT to ACTIVE or CANCELLED, ACTIVE to EXPIRED or TERMINATED. Payments only on ACTIVE leases. A referenced record cannot be deleted (409). A property shows LEASED while an ACTIVE lease covers today. Full list with tests: `docs/01-data-dictionary.md` and `docs/05-test-report.md`.
