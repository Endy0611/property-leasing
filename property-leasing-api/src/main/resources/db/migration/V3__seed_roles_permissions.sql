-- Reference data for every profile: 4 roles, 40 permissions, and the role matrix of docs/01-data-dictionary.md section 4.
-- No users and no passwords here.

INSERT INTO role (name) VALUES ('ADMIN'), ('MANAGER'), ('AGENT'), ('VIEWER');

INSERT INTO permission (code)
SELECT r || ':' || a
FROM unnest(ARRAY['PROPERTY_TYPE', 'OWNER', 'AGENT', 'TENANT', 'PROPERTY', 'LEASE', 'PAYMENT', 'USER', 'ROLE', 'PERMISSION']) AS r,
     unnest(ARRAY['READ', 'CREATE', 'UPDATE', 'DELETE']) AS a;

-- ADMIN: everything
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM role WHERE name = 'ADMIN'), id FROM permission;

-- MANAGER: full CRUD on the 7 core resources, nothing on USER, ROLE, PERMISSION
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM role WHERE name = 'MANAGER'), id FROM permission
WHERE code !~ '^(USER|ROLE|PERMISSION):';

-- AGENT: read reference data; read/create/update tenants, leases, payments; no delete
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM role WHERE name = 'AGENT'), id FROM permission
WHERE code IN ('PROPERTY_TYPE:READ', 'OWNER:READ', 'AGENT:READ', 'PROPERTY:READ',
               'TENANT:READ', 'TENANT:CREATE', 'TENANT:UPDATE',
               'LEASE:READ', 'LEASE:CREATE', 'LEASE:UPDATE',
               'PAYMENT:READ', 'PAYMENT:CREATE', 'PAYMENT:UPDATE');

-- VIEWER: read only on the 7 core resources
INSERT INTO role_permission (role_id, permission_id)
SELECT (SELECT id FROM role WHERE name = 'VIEWER'), id FROM permission
WHERE code IN ('PROPERTY_TYPE:READ', 'OWNER:READ', 'AGENT:READ', 'TENANT:READ',
               'PROPERTY:READ', 'LEASE:READ', 'PAYMENT:READ');
