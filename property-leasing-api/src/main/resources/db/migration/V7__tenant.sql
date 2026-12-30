-- C-014 tenant: person who rents a property through a lease.
CREATE TABLE tenant (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(150),
    phone      VARCHAR(30),
    national_id VARCHAR(40),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uq_tenant_email ON tenant (lower(email)) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX uq_tenant_national_id ON tenant (lower(national_id)) WHERE national_id IS NOT NULL;
