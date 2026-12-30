-- C-012 owner: person or company that owns properties (BR-1).
CREATE TABLE owner (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(150),
    phone      VARCHAR(30),
    address    VARCHAR(255),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uq_owner_email ON owner (lower(email)) WHERE email IS NOT NULL;
