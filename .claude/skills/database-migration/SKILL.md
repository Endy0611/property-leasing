---
name: database-migration
description: Use when adding or changing a table, column, constraint, index or seed data in property-leasing-api with Flyway.
---

# Database migration

1. List `src/main/resources/db/migration` and take the next version. Never edit an applied file.
2. One migration, one purpose: `V<n>__<what>.sql`.
3. Tables per master prompt 3, snake_case, `BIGINT GENERATED ALWAYS AS IDENTITY`, `NOT NULL` by default, `CHECK` for the value rules, FK `ON DELETE RESTRICT`, an index on every FK.
4. The ACTIVE-lease overlap rule is an exclusion constraint and needs `CREATE EXTENSION IF NOT EXISTS btree_gist;` in an earlier migration:
   `EXCLUDE USING gist (property_id WITH =, daterange(start_date, end_date, '[]') WITH &&) WHERE (status = 'ACTIVE')`
5. Seed data goes in a dev-only location, never in `prod`. Include the edge cases in master prompt 9.
6. Update `entity` classes and `docs/01-data-dictionary.md` and `docs/03-relational-model.md` in the same card.
7. Test it on a clean Testcontainers database: migrate from empty, then run the repository tests.
