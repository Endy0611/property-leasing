# 05 - Test report

Course project 07, Property Leasing Management. This report lists what was checked, the real result and where a person adds screenshots.

## 1. Summary

| Check | Command | Result |
|---|---|---|
| Backend tests (JUnit, MockMvc, Testcontainers PostgreSQL 17) | `cd property-leasing-api && ./gradlew test` | **113 tests, 0 failures, 0 errors, 0 skipped** |
| Frontend lint | `cd property-leasing-web && npm run lint` | passes, no warnings |
| Frontend type-check | `cd property-leasing-web && npx tsc --noEmit` | passes |
| Frontend production build | `cd property-leasing-web && npm run build` | passes (routes: `/`, `/[resource]`, `/[resource]/[id]`, `/[resource]/new`, `/login`, `/roles`) |
| Container stack | `docker compose --profile full up -d --build` | API healthy; admin and agent users load every page with status 200 (smoke run, see section 4) |
| Flyway migrations | applied on a fresh database by the tests | V1 to V10 (plus dev-only V1000, V1001 in profile `dev`) |

Tests use a real PostgreSQL in Testcontainers, never H2, so constraints (unique indexes, checks, the overlap exclusion constraint) are really exercised.

## 2. Business rules

Every rule from `docs/01-data-dictionary.md` has at least one test that fails if the rule is broken.

| Rule | What is checked | Test (class: method) |
|---|---|---|
| BR-1 One owner per property | property needs an existing owner and type; referenced owner cannot be deleted | `PropertyControllerTest: unknownOwnerOrTypeIsRejected`, `referencedOwnerAndTypeCannotBeDeleted` |
| BR-2 Lease has one tenant, property and agent | missing or unknown tenant, property or agent is rejected; a tenant can lease several properties | `LeaseControllerTest: invalidInputIs400Or422`, `managerCreatesDraftWithGeneratedNumberAndReadsIt` |
| BR-3 No overlapping ACTIVE leases | overlap is 409 (database exclusion constraint), adjacent dates allowed, last day counts, drafts and finished leases may overlap | `LeaseControllerTest: overlappingActiveLeasesAreRejectedAndAdjacentOnesAllowed`, `draftsMayOverlapAndFinishedLeasesFreeTheDates` |
| BR-4 Lease dates, rent and deposit | end after start, rent above 0, deposit not below 0, deposit defaults to 0 | `LeaseControllerTest: invalidInputIs400Or422`, `depositDefaultsToZero` |
| BR-5 Status moves | DRAFT to ACTIVE or CANCELLED, ACTIVE to EXPIRED or TERMINATED; final states are read-only; active leases only change end date, rent and deposit | `LeaseControllerTest: statusMovesFollowTheLifeCycle`, `draftCanBeCancelledAndActiveCanBeTerminated`, `finalLeasesAreReadOnly`, `activeLeaseOnlyChangesEndDateRentAndDeposit` |
| BR-6 Payment belongs to an ACTIVE lease, amount above 0 | other lease states give 422; zero or negative amount is rejected | `PaymentControllerTest: onlyAnActiveLeaseAcceptsPayments`, `invalidFieldsAreRejected` |
| BR-7 Uniqueness | property code, lease number, payment number, user email, owner/tenant/agent email (case-insensitive, several empty emails allowed), agent licence, tenant national ID | `PropertyControllerTest: duplicateCodeIsConflictIgnoringCase`; `LeaseControllerTest: explicitNumberIsKeptAndDuplicateIsConflict`; `PaymentControllerTest: periodMonthIsNormalisedToFirstDayAndNumbersAreUnique`; `UserControllerTest: validationAndUniqueness`; `OwnerControllerTest`, `AgentControllerTest`, `TenantControllerTest: duplicateEmailIsConflictIgnoringCase`, `severalRecordsWithoutEmailAreAllowed`; `AuthSchemaTest: emailIsUniqueIgnoringCase` |
| BR-8 Referenced records cannot be deleted | 409, nothing cascades | `LeaseControllerTest: referencedRecordsCannotBeDeleted`, `PaymentControllerTest: leaseWithPaymentsCannotBeDeletedButPaymentCanBe`, `PropertyControllerTest: referencedOwnerAndTypeCannotBeDeleted` |
| BR-9 Property shown LEASED while an ACTIVE lease covers today | computed `effectiveStatus`; last day counts; MAINTENANCE is set by hand | `LeaseControllerTest: propertyIsLeasedOnlyWhileAnActiveLeaseCoversToday`, `leasedPropertyShowsLeasedInListsAndLastDayCounts` |

## 3. Security and access control

| Check | Test |
|---|---|
| Login, wrong password, disabled user, unknown user, token of a user disabled later | `AuthControllerTest` (11 tests) |
| No token gives 401; no permission gives 403 | every controller test (`anonymousIs401...`, `viewerCanReadButNotWrite`), `PermissionGuardTest` |
| Role and permission matrix equals the data dictionary (4 roles, 40 permissions) | `AuthSchemaTest: seedHasFourRolesAndFortyPermissions`, `rolePermissionMatrixMatchesTheDataDictionary` |
| AGENT user sees and pays only own leases; an unlinked AGENT user sees nothing | `LeaseControllerTest: agentUserGetsOwnAgentForcedAndSeesOnlyOwnLeases`, `agentUserWithoutLinkedAgentSeesNothingAndCannotCreate`; `PaymentControllerTest: agentUserSeesAndPaysOnlyOwnLeases`, `agentUserWithoutLinkedAgentSeesNothingAndCannotPay` |
| Only ADMIN manages users and role permissions; password never returned; cannot lock yourself out or remove the last admin | `UserControllerTest: onlyAdminCanManageUsers`, `adminCannotLockThemselvesOutOrRemoveTheLastAdmin`; `RoleControllerTest` |
| Sort fields are a whitelist (no SQL from the URL) | `searchFiltersPagingAndSortWhitelist` in each resource test |

## 4. CRUD checks

"Actual" is the result of the automated API test that covers the operation. The screenshot column is for a person to fill from the running app (log in as `admin@leasing.local`, see README); none of the screenshots exist yet.

| ID | Operation | Resource | Expected | Actual (automated) | Screenshot (to add) |
|---|---|---|---|---|---|
| T01 | Create | Property type | New property type saved and listed | Pass (`PropertyTypeControllerTest`) | `docs/evidence/property-types-create.png` |
| T02 | Read / list | Property type | Sample records listed; search, sort and paging work | Pass (`PropertyTypeControllerTest`) | `docs/evidence/property-types-read.png` |
| T03 | Update | Property type | Changed values are saved | Pass (`PropertyTypeControllerTest`) | `docs/evidence/property-types-update.png` |
| T04 | Delete | Property type | Unreferenced record deleted; referenced one refused with 409 | Pass (`PropertyTypeControllerTest`) | `docs/evidence/property-types-delete.png` |
| T05 | Create | Owner | New owner saved and listed | Pass (`OwnerControllerTest`) | `docs/evidence/owners-create.png` |
| T06 | Read / list | Owner | Sample records listed; search, sort and paging work | Pass (`OwnerControllerTest`) | `docs/evidence/owners-read.png` |
| T07 | Update | Owner | Changed values are saved | Pass (`OwnerControllerTest`) | `docs/evidence/owners-update.png` |
| T08 | Delete | Owner | Unreferenced record deleted; referenced one refused with 409 | Pass (`OwnerControllerTest`) | `docs/evidence/owners-delete.png` |
| T09 | Create | Agent | New agent saved and listed | Pass (`AgentControllerTest`) | `docs/evidence/agents-create.png` |
| T10 | Read / list | Agent | Sample records listed; search, sort and paging work | Pass (`AgentControllerTest`) | `docs/evidence/agents-read.png` |
| T11 | Update | Agent | Changed values are saved | Pass (`AgentControllerTest`) | `docs/evidence/agents-update.png` |
| T12 | Delete | Agent | Unreferenced record deleted; referenced one refused with 409 | Pass (`AgentControllerTest`) | `docs/evidence/agents-delete.png` |
| T13 | Create | Tenant | New tenant saved and listed | Pass (`TenantControllerTest`) | `docs/evidence/tenants-create.png` |
| T14 | Read / list | Tenant | Sample records listed; search, sort and paging work | Pass (`TenantControllerTest`) | `docs/evidence/tenants-read.png` |
| T15 | Update | Tenant | Changed values are saved | Pass (`TenantControllerTest`) | `docs/evidence/tenants-update.png` |
| T16 | Delete | Tenant | Unreferenced record deleted; referenced one refused with 409 | Pass (`TenantControllerTest`) | `docs/evidence/tenants-delete.png` |
| T17 | Create | Property | New property saved and listed | Pass (`PropertyControllerTest`) | `docs/evidence/properties-create.png` |
| T18 | Read / list | Property | Sample records listed; search, sort and paging work | Pass (`PropertyControllerTest`) | `docs/evidence/properties-read.png` |
| T19 | Update | Property | Changed values are saved | Pass (`PropertyControllerTest`) | `docs/evidence/properties-update.png` |
| T20 | Delete | Property | Unreferenced record deleted; referenced one refused with 409 | Pass (`PropertyControllerTest`) | `docs/evidence/properties-delete.png` |
| T21 | Create | Lease | New lease saved and listed | Pass (`LeaseControllerTest`) | `docs/evidence/leases-create.png` |
| T22 | Read / list | Lease | Sample records listed; search, sort and paging work | Pass (`LeaseControllerTest`) | `docs/evidence/leases-read.png` |
| T23 | Update | Lease | Changed values are saved | Pass (`LeaseControllerTest`) | `docs/evidence/leases-update.png` |
| T24 | Delete | Lease | Unreferenced record deleted; referenced one refused with 409 | Pass (`LeaseControllerTest`) | `docs/evidence/leases-delete.png` |
| T25 | Create | Payment | New payment saved and listed | Pass (`PaymentControllerTest`) | `docs/evidence/payments-create.png` |
| T26 | Read / list | Payment | Sample records listed; search, sort and paging work | Pass (`PaymentControllerTest`) | `docs/evidence/payments-read.png` |
| T27 | Update | Payment | Changed values are saved | Pass (`PaymentControllerTest`) | `docs/evidence/payments-update.png` |
| T28 | Delete | Payment | Record deleted | Pass (`PaymentControllerTest`) | `docs/evidence/payments-delete.png` |
| T29 | Create | User | New user saved and listed | Pass (`UserControllerTest`) | `docs/evidence/users-create.png` |
| T30 | Read / list | User | Sample records listed; search, sort and paging work | Pass (`UserControllerTest`) | `docs/evidence/users-read.png` |
| T31 | Update | User | Changed values are saved | Pass (`UserControllerTest`) | `docs/evidence/users-update.png` |
| T32 | Delete | User | Record deleted | Pass (`UserControllerTest`) | `docs/evidence/users-delete.png` |

Pages checked with a scripted smoke run against the container stack (status 200, expected heading, no error alert): `/`, `/properties`, `/leases`, `/payments`, `/tenants`, `/users`, `/users/1`, `/users/new`, `/roles`, `/roles?role=2`, `/leases/2`, `/payments/1` as admin; `/leases` and `/payments` as an agent user (only own records), `/users` as an agent user (shows "no permission").

## 5. Not covered by automation (a person checks)

- Screenshots for section 4 and the browser flow: login, create, edit, delete, lease status buttons, roles page.
- Keyboard and screen-reader use of the forms; visual layout on a phone width.
- Frontend form validation messages and one happy path per resource are checked by hand; there are no browser tests.
- Production profile (`SPRING_PROFILES_ACTIVE=prod`) was not started; it needs `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET`.

## 6. Known limits

- A user has exactly one role in the screens (the API accepts several).
- The four roles are fixed; ADMIN permissions cannot change (see Assumptions in `docs/01-data-dictionary.md`).
- Payment edits are allowed only while the lease is ACTIVE.
