# 01. Requirements and Data Dictionary

Project 07, Property Leasing Management. Names below (tables, columns, roles, permissions) are the names used in the database, the API and the UI.

## 1. Requirements in short

A property leasing agency keeps **properties** (each with one **owner** and one **property type**), **tenants** and **agents**. A tenant rents a property through a **lease** handled by one agent. A tenant pays rent in **payments** against a lease. Staff sign in and see only what their **role** allows.

Business rules (full text in the master prompt section 2):

| Id | Rule |
|---|---|
| BR-1 | An owner owns many properties. A property has exactly one owner. |
| BR-2 | A tenant can sign leases for different properties over time. A lease belongs to one tenant, one property, one agent. |
| BR-3 | A property never has two ACTIVE leases with overlapping dates (inclusive ends). Starting the day after another ends is allowed. |
| BR-4 | A lease has start date, end date (after start), monthly rent (> 0), deposit (>= 0), status. |
| BR-5 | Lease status moves only DRAFT -> ACTIVE or CANCELLED; ACTIVE -> EXPIRED or TERMINATED. Final states never change. |
| BR-6 | A payment belongs to one lease, only an ACTIVE lease accepts it, amount > 0. |
| BR-7 | Unique: property code, lease number, payment number, user email, and tenant/owner/agent email when given. |
| BR-8 | A referenced record cannot be deleted (HTTP 409). No cascade deletes. |
| BR-9 | A property is shown LEASED while an ACTIVE lease covers today; otherwise AVAILABLE or MAINTENANCE (set by hand). |

## 2. Entities

Conventions: primary key `id BIGINT GENERATED ALWAYS AS IDENTITY`. `NN` = NOT NULL. Money is `NUMERIC(12,2)` (USD). Dates are `DATE`; audit timestamps are `TIMESTAMPTZ`. Every foreign key is `ON DELETE RESTRICT` and indexed. Every core table also has `created_at` and `updated_at` (`TIMESTAMPTZ NN`, filled by JPA auditing); they are not repeated in the tables below. The two associative tables have no audit columns.

### property_type
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| name | VARCHAR(80) | NN, UNIQUE | Apartment, House, Villa, Shop... |
| description | VARCHAR(255) | | |

### owner
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| full_name | VARCHAR(120) | NN | |
| email | VARCHAR(150) | UNIQUE when present | |
| phone | VARCHAR(30) | | |
| address | VARCHAR(255) | | |

### agent
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| full_name | VARCHAR(120) | NN | |
| email | VARCHAR(150) | UNIQUE when present | |
| phone | VARCHAR(30) | | |
| license_no | VARCHAR(40) | NN, UNIQUE | Professional licence number. |

### tenant
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| full_name | VARCHAR(120) | NN | |
| email | VARCHAR(150) | UNIQUE when present | |
| phone | VARCHAR(30) | | |
| national_id | VARCHAR(40) | UNIQUE when present | ID or passport number. |

### property
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| code | VARCHAR(30) | NN, UNIQUE | Business code, for example `PRP-0001`. |
| title | VARCHAR(150) | NN | |
| address | VARCHAR(255) | NN | |
| city | VARCHAR(80) | NN | |
| bedrooms | SMALLINT | NN, default 0, CHECK >= 0 | |
| bathrooms | SMALLINT | NN, default 0, CHECK >= 0 | |
| area_sqm | NUMERIC(8,2) | CHECK > 0 when present | |
| status | VARCHAR(20) | NN, default `AVAILABLE`, CHECK IN (`AVAILABLE`,`MAINTENANCE`) | Manual status. `LEASED` is never stored (see A-7). |
| property_type_id | BIGINT | NN, FK -> property_type(id) | |
| owner_id | BIGINT | NN, FK -> owner(id) | BR-1. |

Derived, not stored: `effective_status` (`LEASED` | `AVAILABLE` | `MAINTENANCE`), BR-9.

### lease
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| lease_no | VARCHAR(30) | NN, UNIQUE | Business number, for example `L-000001`. |
| start_date | DATE | NN | |
| end_date | DATE | NN, CHECK end_date > start_date | |
| monthly_rent | NUMERIC(12,2) | NN, CHECK > 0 | Rent is stored per lease. |
| deposit | NUMERIC(12,2) | NN, default 0, CHECK >= 0 | |
| status | VARCHAR(20) | NN, default `DRAFT`, CHECK IN (`DRAFT`,`ACTIVE`,`EXPIRED`,`TERMINATED`,`CANCELLED`) | |
| property_id | BIGINT | NN, FK -> property(id) | |
| tenant_id | BIGINT | NN, FK -> tenant(id) | |
| agent_id | BIGINT | NN, FK -> agent(id) | |

Table constraint (BR-3): `EXCLUDE USING gist (property_id WITH =, daterange(start_date, end_date, '[]') WITH &&) WHERE (status = 'ACTIVE')`.

### payment
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| payment_no | VARCHAR(30) | NN, UNIQUE | Business number, for example `P-000001`. |
| payment_date | DATE | NN | Day the money arrived. |
| period_month | DATE | NN, CHECK day = 1 | First day of the month being paid for. |
| amount | NUMERIC(12,2) | NN, CHECK > 0 | |
| method | VARCHAR(20) | NN, CHECK IN (`CASH`,`BANK_TRANSFER`,`CARD`,`MOBILE_PAYMENT`) | |
| note | VARCHAR(255) | | |
| lease_id | BIGINT | NN, FK -> lease(id) | BR-6. |

### app_user
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| email | VARCHAR(150) | NN, UNIQUE (case-insensitive) | Login name. |
| password_hash | VARCHAR(100) | NN | BCrypt hash. Never returned or logged. |
| full_name | VARCHAR(120) | NN | |
| enabled | BOOLEAN | NN, default true | |
| agent_id | BIGINT | FK -> agent(id), UNIQUE when present | Optional link; required for users holding role AGENT (service rule). |

### role
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| name | VARCHAR(40) | NN, UNIQUE | `ADMIN`, `MANAGER`, `AGENT`, `VIEWER`. |

### permission
| Column | Type | Constraints | Meaning |
|---|---|---|---|
| id | BIGINT | PK | |
| code | VARCHAR(60) | NN, UNIQUE, pattern `RESOURCE:ACTION` | For example `LEASE:CREATE`. |

### user_role (associative: app_user M:N role)
| Column | Type | Constraints |
|---|---|---|
| user_id | BIGINT | PK part, FK -> app_user(id) |
| role_id | BIGINT | PK part, FK -> role(id) |

### role_permission (associative: role M:N permission)
| Column | Type | Constraints |
|---|---|---|
| role_id | BIGINT | PK part, FK -> role(id) |
| permission_id | BIGINT | PK part, FK -> permission(id) |

## 3. Relationships (min..max, "left side has")

| Relationship | Cardinality | Implemented by |
|---|---|---|
| owner - property | owner 1..1 owns 0..N property | property.owner_id |
| property_type - property | property_type 1..1 classifies 0..N property | property.property_type_id |
| property - lease | property 1..1 has 0..N lease | lease.property_id |
| tenant - lease | tenant 1..1 signs 0..N lease | lease.tenant_id |
| agent - lease | agent 1..1 handles 0..N lease | lease.agent_id |
| lease - payment | lease 1..1 receives 0..N payment | payment.lease_id |
| agent - app_user | agent 0..1 is linked to 0..1 app_user | app_user.agent_id |
| app_user - role | app_user 0..N has 0..N role | user_role |
| role - permission | role 0..N grants 0..N permission | role_permission |
| tenant - property (M:N) | resolved by `lease` (carries dates, rent, deposit, status) | lease |

## 4. Roles and permissions

Permission code = `RESOURCE:ACTION`. Resources: `PROPERTY_TYPE`, `OWNER`, `AGENT`, `TENANT`, `PROPERTY`, `LEASE`, `PAYMENT`, `USER`, `ROLE`, `PERMISSION`. Actions: `READ`, `CREATE`, `UPDATE`, `DELETE`. That is 40 permissions, seeded.

| Role | Permissions | Record scope |
|---|---|---|
| ADMIN | all 40 | all rows |
| MANAGER | READ, CREATE, UPDATE, DELETE on the 7 core resources (PROPERTY_TYPE, OWNER, AGENT, TENANT, PROPERTY, LEASE, PAYMENT). Nothing on USER, ROLE, PERMISSION. | all rows |
| AGENT | READ on PROPERTY_TYPE, OWNER, AGENT, PROPERTY. READ, CREATE, UPDATE on TENANT, LEASE, PAYMENT. No DELETE. | LEASE and PAYMENT only for own leases (`lease.agent_id` = the user's linked agent). Other rows answer 404. |
| VIEWER | READ on the 7 core resources | all rows, read only |

The admin screen edits `user_role` and `role_permission`, so nothing is hard-coded per role. Only the `@PreAuthorize` authority names are in code.

## 5. Decisions on the open points (master prompt section 14)

| # | Question | Decision |
|---|---|---|
| 1 | "Spring Boot version 25" | Java 25 with the current stable Spring Boot (4.2.1 at build time). |
| 2 | Roles and permissions | As in section 4 above. |
| 3 | One owner per property or co-owners | One owner per property (BR-1). |
| 4 | Currency | USD only, two decimals. |
| 5 | UI kit | Tailwind CSS only, small own components. No shadcn/ui. |

## 6. Assumptions

- A-1 One owner per property; one agent per lease; rent is stored per lease, not per property.
- A-2 Money is USD with two decimals, `BigDecimal` in Java, `NUMERIC(12,2)` in PostgreSQL.
- A-3 No soft delete. A record that is referenced cannot be deleted (409); an unreferenced one is removed for real.
- A-4 Primary keys are `BIGINT` identity. Business numbers (`code`, `lease_no`, `payment_no`) are separate unique columns. If the client leaves `lease_no` or `payment_no` empty, the server generates it from a database sequence (`L-000001`, `P-000001`). `property.code` is always supplied by the client.
- A-5 Emails are compared case-insensitively. A missing email is allowed on owner, agent and tenant, and not counted as a duplicate.
- A-6 Audit columns `created_at` and `updated_at` exist on core tables (not in the master prompt table; added for traceability).
- A-7 `property.status` stores only `AVAILABLE` or `MAINTENANCE`. `effective_status` is computed: `LEASED` when an ACTIVE lease has `start_date <= today <= end_date`, otherwise the stored status. The API returns both `status` and `effectiveStatus`. The API rejects `LEASED` as an input.
- A-8 Only ACTIVE leases are checked for overlap. DRAFT leases may overlap each other; the check runs when a lease becomes ACTIVE and when an ACTIVE lease changes its dates.
- A-9 Status moves are explicit actions (`POST /leases/{id}/status`). There is no scheduled job that expires leases by date.
- A-10 A DRAFT lease can change any field. An ACTIVE lease can change `end_date`, `monthly_rent` and `deposit` only (overlap re-checked). EXPIRED, TERMINATED and CANCELLED leases are read-only.
- A-11 A payment can be created or updated only while its lease is ACTIVE. A payment is not changed or moved to another lease afterwards. Payments on a lease that later ended stay and can be read.
- A-12 `period_month` is stored as the first day of the month. The same month may be paid in more than one payment (partial payments).
- A-13 A user with role AGENT must be linked to an agent (`app_user.agent_id`). When such a user creates a lease, `agent_id` is forced to the linked agent.
- A-14 Login tokens are JWT access tokens that live 60 minutes. There is no refresh token and no self-registration; admins create users.
- A-15 Passwords are BCrypt hashes. Dev seed users exist only in the `dev` profile. Nothing is seeded with a default password in `prod`.
- A-16 Lists are always paged (`page` from 0, `size` default 10, max 100).
- A-17 The four roles are fixed (not created or deleted in the app). The ADMIN permissions cannot change. Other roles can have permissions changed in the Roles screen, effective at once.
- A-18 The user screen assigns one role per user. The API accepts a set of roles. A user with the AGENT role must be linked to an agent no other user uses; users with other roles must not be linked.
- A-19 The last enabled ADMIN cannot be disabled, deleted or lose the ADMIN role, and nobody can disable, delete or demote themselves.
