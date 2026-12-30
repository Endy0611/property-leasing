---
paths:
  - "**/property-leasing-api/**/*.java"
  - "**/property-leasing-api/**/*.sql"
  - "**/property-leasing-web/**/*.ts"
  - "**/property-leasing-web/**/*.tsx"
---

# Business invariants

If a request breaks one of these, say so and ask. Full text: master prompt section 2 and 7.

- A property never has two ACTIVE leases with overlapping dates (inclusive). Enforced in the service and by the database.
- Lease status moves only: DRAFT to ACTIVE or CANCELLED; ACTIVE to EXPIRED or TERMINATED. A final state never changes.
- A payment is allowed only on an ACTIVE lease, amount > 0.
- A referenced record is never deleted: return 409 with a clear message. No cascade deletes.
- Unique: property code, lease no, payment no, user email.
- Money is `BigDecimal`/`NUMERIC`, two decimals.
- Permissions are checked on the server for every create, update and delete, and records are limited by role (AGENT sees only own leases; not allowed means 404). The UI hiding a button is not a check.
- Never store or log a plain password or a token. Passwords are BCrypt hashes.
