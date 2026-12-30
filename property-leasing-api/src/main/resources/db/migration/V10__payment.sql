-- C-017 payment: rent paid against one lease (BR-6, BR-7).
CREATE SEQUENCE payment_no_seq START WITH 1;

CREATE TABLE payment (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payment_no   VARCHAR(30)   NOT NULL,
    lease_id     BIGINT        NOT NULL REFERENCES lease (id) ON DELETE RESTRICT,
    payment_date DATE          NOT NULL,
    period_month DATE          NOT NULL,
    amount       NUMERIC(12,2) NOT NULL,
    method       VARCHAR(20)   NOT NULL,
    note         VARCHAR(255),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_payment_amount CHECK (amount > 0),
    CONSTRAINT ck_payment_period CHECK (EXTRACT(DAY FROM period_month) = 1),
    CONSTRAINT ck_payment_method CHECK (method IN ('CASH', 'BANK_TRANSFER', 'CARD', 'MOBILE_PAYMENT'))
);

CREATE UNIQUE INDEX uq_payment_no ON payment (lower(payment_no));
CREATE INDEX ix_payment_lease ON payment (lease_id);
CREATE INDEX ix_payment_date ON payment (payment_date);
