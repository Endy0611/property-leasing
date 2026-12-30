# 04. Class Diagram

Classes match `com.endy.leasing.model.entity`. Table names are in the notes. Join tables `user_role` and `role_permission` are mapped with `@ManyToMany`/`@JoinTable`, so they appear as the `roles` and `permissions` collections. All associations are `LAZY`.

Image for the submission: `docs/img/class-diagram.svg` (exported from the Mermaid block below).

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -Long id
        -Instant createdAt
        -Instant updatedAt
    }
    class PropertyType {
        -String name
        -String description
    }
    class Owner {
        -String fullName
        -String email
        -String phone
        -String address
    }
    class Agent {
        -String fullName
        -String email
        -String phone
        -String licenseNo
    }
    class Tenant {
        -String fullName
        -String email
        -String phone
        -String nationalId
    }
    class Property {
        -String code
        -String title
        -String address
        -String city
        -Integer bedrooms
        -Integer bathrooms
        -BigDecimal areaSqm
        -PropertyStatus status
    }
    class Lease {
        -String leaseNo
        -LocalDate startDate
        -LocalDate endDate
        -BigDecimal monthlyRent
        -BigDecimal deposit
        -LeaseStatus status
    }
    class Payment {
        -String paymentNo
        -LocalDate paymentDate
        -LocalDate periodMonth
        -BigDecimal amount
        -PaymentMethod method
        -String note
    }
    class AppUser {
        -String email
        -String passwordHash
        -String fullName
        -boolean enabled
    }
    class Role {
        -String name
    }
    class Permission {
        -String code
    }
    class PropertyStatus {
        <<enumeration>>
        AVAILABLE
        MAINTENANCE
    }
    class LeaseStatus {
        <<enumeration>>
        DRAFT
        ACTIVE
        EXPIRED
        TERMINATED
        CANCELLED
    }
    class PaymentMethod {
        <<enumeration>>
        CASH
        BANK_TRANSFER
        CARD
        MOBILE_PAYMENT
    }

    BaseEntity <|-- PropertyType
    BaseEntity <|-- Owner
    BaseEntity <|-- Agent
    BaseEntity <|-- Tenant
    BaseEntity <|-- Property
    BaseEntity <|-- Lease
    BaseEntity <|-- Payment
    BaseEntity <|-- AppUser
    BaseEntity <|-- Role
    BaseEntity <|-- Permission

    Owner "1" --> "0..*" Property : properties
    PropertyType "1" --> "0..*" Property : properties
    Property "1" --> "0..*" Lease : leases
    Tenant "1" --> "0..*" Lease : leases
    Agent "1" --> "0..*" Lease : leases
    Lease "1" --> "0..*" Payment : payments
    Agent "0..1" -- "0..1" AppUser : agent
    AppUser "0..*" --> "0..*" Role : roles (user_role)
    Role "0..*" --> "0..*" Permission : permissions (role_permission)
    Property ..> PropertyStatus
    Lease ..> LeaseStatus
    Payment ..> PaymentMethod
```

Notes
- The owning side of each association is the `*ToOne` field on the child (`Property.owner`, `Lease.property`, `Lease.tenant`, `Lease.agent`, `Payment.lease`, `Property.propertyType`, `AppUser.agent`). The collections in the diagram (`Owner.properties` and so on) are not mapped in the entities, to avoid loading them by accident; queries go through repositories. The arrows show the navigability in the domain model.
- `AppUser.roles` and `Role.permissions` are mapped `@ManyToMany` on the owning side with `@JoinTable`.
- Layers on top of the entities: `controller` -> `service` (interface) -> `service.impl` -> `repository` -> entity. DTOs live in `model.dto.request` and `model.dto.response`.
- `Property.effectiveStatus` is not a field; the service computes it.
