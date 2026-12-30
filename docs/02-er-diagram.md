# 02. ER Diagram

Names equal the tables in `01-data-dictionary.md`. Cardinality is read on each end: `||` exactly one (1..1), `|o` zero or one (0..1), `o{` zero or many (0..N).

Image for the submission: `docs/img/er-diagram.svg` (exported from the Mermaid block below).

```mermaid
erDiagram
    property_type ||--o{ property : "classifies"
    owner ||--o{ property : "owns"
    property ||--o{ lease : "is leased by"
    tenant ||--o{ lease : "signs"
    agent ||--o{ lease : "handles"
    lease ||--o{ payment : "receives"
    agent |o--o| app_user : "is linked to"
    app_user ||--o{ user_role : "has"
    role ||--o{ user_role : "is given by"
    role ||--o{ role_permission : "grants"
    permission ||--o{ role_permission : "is granted by"

    property_type {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
    }
    owner {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR address
    }
    agent {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR license_no UK
    }
    tenant {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR national_id UK
    }
    property {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR title
        VARCHAR address
        VARCHAR city
        SMALLINT bedrooms
        SMALLINT bathrooms
        NUMERIC area_sqm
        VARCHAR status
        BIGINT property_type_id FK
        BIGINT owner_id FK
    }
    lease {
        BIGINT id PK
        VARCHAR lease_no UK
        DATE start_date
        DATE end_date
        NUMERIC monthly_rent
        NUMERIC deposit
        VARCHAR status
        BIGINT property_id FK
        BIGINT tenant_id FK
        BIGINT agent_id FK
    }
    payment {
        BIGINT id PK
        VARCHAR payment_no UK
        DATE payment_date
        DATE period_month
        NUMERIC amount
        VARCHAR method
        VARCHAR note
        BIGINT lease_id FK
    }
    app_user {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        BOOLEAN enabled
        BIGINT agent_id FK
    }
    role {
        BIGINT id PK
        VARCHAR name UK
    }
    permission {
        BIGINT id PK
        VARCHAR code UK
    }
    user_role {
        BIGINT user_id PK
        BIGINT role_id PK
    }
    role_permission {
        BIGINT role_id PK
        BIGINT permission_id PK
    }
```

## Cardinalities (min..max on both sides)

| # | Left entity | Left | Relationship | Right | Right entity | Rule |
|---|---|---|---|---|---|---|
| 1 | owner | 1..1 | owns | 0..N | property | BR-1 |
| 2 | property_type | 1..1 | classifies | 0..N | property | |
| 3 | property | 1..1 | is leased by | 0..N | lease | BR-2, BR-3 |
| 4 | tenant | 1..1 | signs | 0..N | lease | BR-2 |
| 5 | agent | 1..1 | handles | 0..N | lease | BR-2 |
| 6 | lease | 1..1 | receives | 0..N | payment | BR-6 |
| 7 | agent | 0..1 | is linked to | 0..1 | app_user | optional link |
| 8 | app_user | 1..1 | has | 0..N | user_role | |
| 9 | role | 1..1 | is given by | 0..N | user_role | |
| 10 | role | 1..1 | grants | 0..N | role_permission | |
| 11 | permission | 1..1 | is granted by | 0..N | role_permission | |

Read the other direction too: a property has exactly one owner (`property` 0..N to `owner` 1..1), a lease has exactly one property, one tenant and one agent, a payment has exactly one lease.

## Many-to-many relationships and how they are resolved

| M:N | Associative entity | Own attributes |
|---|---|---|
| tenant and property (over time) | `lease` | lease_no, start_date, end_date, monthly_rent, deposit, status, agent_id |
| app_user and role | `user_role` | none (PK = user_id + role_id) |
| role and permission | `role_permission` | none (PK = role_id + permission_id) |

`lease` also carries the overlap constraint (BR-3): no two ACTIVE rows for the same `property_id` with overlapping `[start_date, end_date]`.
