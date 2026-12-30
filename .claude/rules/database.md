---
paths:
  - "**/*.sql"
  - "**/db/migration/**"
  - "**/model/entity/**"
---

# Database

- Flyway only: `V<n>__<what>.sql`. Never edit an applied migration. Take the next number, and check the real folder first. `ddl-auto` is `validate`.
- snake_case. `BIGINT GENERATED ALWAYS AS IDENTITY`. `NOT NULL` by default. `CHECK` for rent > 0, deposit >= 0, end_date > start_date, amount > 0, status values.
- FK `ON DELETE RESTRICT`. Index every FK and filter column. Money is `NUMERIC(12,2)` and `BigDecimal`, never `double`.
- The no-overlap rule for ACTIVE leases is an exclusion constraint (master prompt 9). Do not drop it.
- Entities and tables use the names in master prompt 3. A new table or column needs a note in the data dictionary.
- See skill `database-migration`.
