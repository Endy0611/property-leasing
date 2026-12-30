-- C-011 property_type: classifies properties (BR-1 neighbour table). Seeded with common types.
CREATE TABLE property_type (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_property_type_name UNIQUE (name)
);

INSERT INTO property_type (name, description) VALUES
    ('Apartment', 'Unit in a multi-storey residential building'),
    ('House', 'Detached or semi-detached family house'),
    ('Villa', 'Large house with garden'),
    ('Studio', 'Single-room living space'),
    ('Shop', 'Retail space'),
    ('Office', 'Commercial office space');
