# 03. Relational Model

Derived from `02-er-diagram.md`. PK = primary key, FK = foreign key, UK = unique. All FKs are `ON DELETE RESTRICT`. Audit columns `created_at`, `updated_at` exist on the core tables (see the data dictionary) and are left out here for readability.

## Relations

```
property_type (id PK, name UK, description)

owner (id PK, full_name, email UK*, phone, address)

agent (id PK, full_name, email UK*, phone, license_no UK)

tenant (id PK, full_name, email UK*, phone, national_id UK*)

property (id PK, code UK, title, address, city, bedrooms, bathrooms, area_sqm, status,
          property_type_id FK -> property_type.id,
          owner_id FK -> owner.id)

lease (id PK, lease_no UK, start_date, end_date, monthly_rent, deposit, status,
       property_id FK -> property.id,
       tenant_id   FK -> tenant.id,
       agent_id    FK -> agent.id)

payment (id PK, payment_no UK, payment_date, period_month, amount, method, note,
         lease_id FK -> lease.id)

app_user (id PK, email UK, password_hash, full_name, enabled,
          agent_id FK* -> agent.id, UK*)

role (id PK, name UK)

permission (id PK, code UK)

user_role (user_id FK -> app_user.id, role_id FK -> role.id)           PK (user_id, role_id)

role_permission (role_id FK -> role.id, permission_id FK -> permission.id)   PK (role_id, permission_id)
```

`*` = unique only when the value is present (partial unique index `WHERE col IS NOT NULL`; emails are compared with `lower(email)`).

## Foreign keys

| Child table | Column | Parent | Nullable | On delete |
|---|---|---|---|---|
| property | property_type_id | property_type(id) | no | RESTRICT |
| property | owner_id | owner(id) | no | RESTRICT |
| lease | property_id | property(id) | no | RESTRICT |
| lease | tenant_id | tenant(id) | no | RESTRICT |
| lease | agent_id | agent(id) | no | RESTRICT |
| payment | lease_id | lease(id) | no | RESTRICT |
| app_user | agent_id | agent(id) | yes | RESTRICT |
| user_role | user_id | app_user(id) | no | RESTRICT |
| user_role | role_id | role(id) | no | RESTRICT |
| role_permission | role_id | role(id) | no | RESTRICT |
| role_permission | permission_id | permission(id) | no | RESTRICT |

## Constraints beyond keys

| Table | Constraint |
|---|---|
| property | `bedrooms >= 0`, `bathrooms >= 0`, `area_sqm > 0`, `status IN ('AVAILABLE','MAINTENANCE')` |
| lease | `end_date > start_date`, `monthly_rent > 0`, `deposit >= 0`, `status IN ('DRAFT','ACTIVE','EXPIRED','TERMINATED','CANCELLED')` |
| lease | `EXCLUDE USING gist (property_id WITH =, daterange(start_date, end_date, '[]') WITH &&) WHERE (status = 'ACTIVE')` (needs `btree_gist`) |
| payment | `amount > 0`, `method IN ('CASH','BANK_TRANSFER','CARD','MOBILE_PAYMENT')`, `EXTRACT(DAY FROM period_month) = 1` |
| permission | `code ~ '^[A-Z_]+:(READ|CREATE|UPDATE|DELETE)$'` |

## Indexes (besides PK and UK)

Every FK column; plus `lease(status)`, `lease(start_date, end_date)`, `property(status)`, `property(city)`, `payment(payment_date)`, `payment(period_month)`, `tenant(full_name)`, `owner(full_name)`, `agent(full_name)`.

## Normalisation note

Every table is in 3NF: non-key columns depend on the key only. Rent and deposit sit on `lease` (they change per contract, not per property). The owner name is not copied into `property`. `effective_status` of a property is computed, not stored, so it cannot drift from the leases.

## Business numbers

`lease_no` and `payment_no` default from sequences `lease_no_seq` and `payment_no_seq` (`L-000001`, `P-000001`) when the client does not supply one.
