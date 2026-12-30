---
name: backend-endpoint
description: Use when writing or changing a Spring Boot endpoint, service or query in property-leasing-api. Gives the build order, permission and record-scope checks, error mapping and tests.
---

# Backend endpoint

## 1. Look first
Open the closest existing resource (controller, service impl, DTOs, tests). Copy its layering, naming, paging and error handling. For the first resource, follow master prompt 5 and 8.

## 2. Build order
1. Migration if needed (`database-migration`).
2. Entity and repository (query with the scope in `WHERE`, not filtered later in Java).
3. Request/response DTOs, validation, mapper in `utils`.
4. Service interface and impl: rule, record scope, `@Transactional`.
5. Controller: `@PreAuthorize`, `@Valid`, status codes, Swagger annotations.
6. Tests.

## 3. Decide for each endpoint
| Question | Answer needed |
|---|---|
| Which permission? | `RESOURCE:ACTION` from the seed |
| Which rows may this user see? | all, or own (AGENT: own leases) |
| Not allowed to see it? | 404 |
| Duplicate unique value? | 409 with the field name |
| Referenced by other rows on delete? | 409, no cascade |
| Business rule broken? | 422 with a clear message |

## 4. Tests
Success, invalid input (400), no token (401), wrong role (403), other agent's record (404), not found, conflict (409), and the rule itself. Check saved rows as well as the response.

## 5. Finish
Run the one test class, then the full build once. Report the real output.
