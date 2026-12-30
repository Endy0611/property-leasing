-- C-013 agent: staff member who handles leases; app_user.agent_id links a login to an agent.
CREATE TABLE agent (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(150),
    phone      VARCHAR(30),
    license_no VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uq_agent_email ON agent (lower(email)) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX uq_agent_license_no ON agent (lower(license_no)) WHERE license_no IS NOT NULL;

-- AGENT users must be linked to an agent row (lease scope, see data dictionary A-6).
ALTER TABLE app_user ADD COLUMN agent_id BIGINT REFERENCES agent (id) ON DELETE RESTRICT;
CREATE UNIQUE INDEX uq_app_user_agent ON app_user (agent_id) WHERE agent_id IS NOT NULL;
