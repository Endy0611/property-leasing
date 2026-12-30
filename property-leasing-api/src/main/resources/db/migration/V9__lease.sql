-- C-016 lease: one tenant rents one property through one agent (BR-2..BR-5).
CREATE SEQUENCE lease_no_seq START WITH 1;

CREATE TABLE lease (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    lease_no     VARCHAR(30)   NOT NULL,
    start_date   DATE          NOT NULL,
    end_date     DATE          NOT NULL,
    monthly_rent NUMERIC(12,2) NOT NULL,
    deposit      NUMERIC(12,2) NOT NULL DEFAULT 0,
    status       VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    property_id  BIGINT        NOT NULL REFERENCES property (id) ON DELETE RESTRICT,
    tenant_id    BIGINT        NOT NULL REFERENCES tenant (id) ON DELETE RESTRICT,
    agent_id     BIGINT        NOT NULL REFERENCES agent (id) ON DELETE RESTRICT,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_lease_dates CHECK (end_date > start_date),
    CONSTRAINT ck_lease_rent CHECK (monthly_rent > 0),
    CONSTRAINT ck_lease_deposit CHECK (deposit >= 0),
    CONSTRAINT ck_lease_status CHECK (status IN ('DRAFT', 'ACTIVE', 'EXPIRED', 'TERMINATED', 'CANCELLED')),
    -- BR-3: a property never has two ACTIVE leases with overlapping dates (inclusive ends).
    CONSTRAINT no_overlapping_active_leases EXCLUDE USING gist (
        property_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    ) WHERE (status = 'ACTIVE')
);

CREATE UNIQUE INDEX uq_lease_no ON lease (lower(lease_no));
CREATE INDEX ix_lease_property ON lease (property_id);
CREATE INDEX ix_lease_tenant ON lease (tenant_id);
CREATE INDEX ix_lease_agent ON lease (agent_id);
