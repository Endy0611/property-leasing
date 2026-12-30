---
paths:
  - "**/src/test/**"
  - "**/*.test.ts"
  - "**/*.test.tsx"
---

# Testing

- A bug fix starts with a test that fails because of the bug.
- A test must fail if the behavior breaks: check saved rows and results, not only that a mock was called.
- Use PostgreSQL through Testcontainers for migrations, constraints and the overlap rule. Never H2.
- Each business rule BR-1 to BR-9 has a test. Controller tests cover 400, 401, 403, 404 and 409.
- Control the clock in tests. No `sleep`.
- Never disable, skip or loosen a test to get a green build.
- Test evidence for the course goes in `docs/05-test-report.md`. Screenshots are taken by a person.
