---
paths:
  - "**/property-leasing-api/**/*.java"
  - "**/property-leasing-api/**/*.yml"
  - "**/property-leasing-api/**/*.gradle"
---

# Backend

- Package `com.endy.leasing`, MVC folders exactly as in master prompt section 5: `config`, `constraint`, `controller`, `exception`, `model/entity`, `model/dto/request`, `model/dto/response`, `repository`, `service`, `service/impl`, `utils`. Keep the layout. Do not move files to match a document.
- Controller: HTTP only. Service: rules, record scope, `@Transactional`. Repository: queries. Entities never leave the service.
- DTOs: request records with validation annotations, response records. Map in `utils`, not in the controller.
- Lombok `@Getter @Setter @Builder` on entities. No `@Data` on entities. Lazy associations. Every list is paged.
- Errors go through `GlobalExceptionHandler` with the body in master prompt 8. No `try/catch` in controllers.
- Config: `application.yml` + `application-dev.yml` + `application-prod.yml`. Secrets from env vars only.
- Every endpoint answers: which permission, which rows, what if not allowed (404), what if sent twice. See skill `backend-endpoint`.
- Say why you chose a lock or a version check.
