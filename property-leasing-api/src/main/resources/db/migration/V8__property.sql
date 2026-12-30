-- C-015 property: a rentable unit with exactly one owner and one type (BR-1).
-- status stores only the manual state; LEASED is derived from ACTIVE leases (BR-9, assumption A-7).
CREATE TABLE property (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code             VARCHAR(30)  NOT NULL,
    title            VARCHAR(150) NOT NULL,
    address          VARCHAR(255) NOT NULL,
    city             VARCHAR(80)  NOT NULL,
    bedrooms         SMALLINT     NOT NULL DEFAULT 0,
    bathrooms        SMALLINT     NOT NULL DEFAULT 0,
    area_sqm         NUMERIC(8,2),
    status           VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    property_type_id BIGINT       NOT NULL REFERENCES property_type (id) ON DELETE RESTRICT,
    owner_id         BIGINT       NOT NULL REFERENCES owner (id) ON DELETE RESTRICT,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_property_bedrooms CHECK (bedrooms >= 0),
    CONSTRAINT ck_property_bathrooms CHECK (bathrooms >= 0),
    CONSTRAINT ck_property_area CHECK (area_sqm IS NULL OR area_sqm > 0),
    CONSTRAINT ck_property_status CHECK (status IN ('AVAILABLE', 'MAINTENANCE'))
);

CREATE UNIQUE INDEX uq_property_code ON property (lower(code));
CREATE INDEX ix_property_owner ON property (owner_id);
CREATE INDEX ix_property_type ON property (property_type_id);
CREATE INDEX ix_property_city ON property (lower(city));
