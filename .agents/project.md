# Project profile

What is particular to this project. Read only the part you need.

## Owner
- Language: English, simple words. Casual and brief
- Prefers: recommendations over repeated questions, minimal new files and classes, targeted fixes over broad refactors, files delivered one by one (no zips)
- Models: Sonnet 5.5, medium effort, only (main session and agents)

## Commands (inside the app folder)
| What | API (`property-leasing-api`) | UI (`property-leasing-web`, use the package manager of the lockfile) |
|---|---|---|
| One test | `./gradlew test -q --tests "*ClassName*"` (Windows: `.\gradlew.bat`) | the test runner with the file path |
| Full check | `./gradlew build -q` | lint, type-check, build |
| Run | `./gradlew bootRun --args='--spring.profiles.active=dev'` | the `dev` script |
| Database | `docker compose up -d postgres` from the root | |

Needs JDK 25 and Docker.

## Which section of the master prompt
Find it with a search for `^## 5`, then read only to the next heading.

| Work | Sections |
|---|---|
| Goal, grading, deliverables | 1 |
| Business rules, roles | 2, 7 |
| Entities, relationships, assumptions | 3 |
| Tech stack | 4 |
| Backend structure and rules | 5 |
| Frontend structure and rules | 6 |
| Auth and RBAC | 7 |
| API conventions | 8 |
| Database and migrations | 9 |
| Tests and test evidence | 10 |
| Diagrams and docs | 11 |
| Phases P0 to P6 | 12 |
| Definition of done | 13 |
| Open decisions | 14 |

## Files that many cards change
Cards that touch one of these run one after the other:
- the migration folder (version numbers)
- the security configuration, the error handler and the roles/permissions seed
- `build.gradle`, `package.json`, `docker-compose.yml` and `.env.example`
- the sidebar and the shared `service/` fetch client in the UI

## Never delete
Applied migrations, Docker volumes, real `.env` files.

## Only a person can check
- The diagrams are readable at normal size
- The screens feel usable
- The submission folder is complete
