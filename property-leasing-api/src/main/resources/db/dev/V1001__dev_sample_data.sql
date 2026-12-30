-- DEV ONLY sample data with edge cases (profile dev adds classpath:db/dev). Never runs in prod.
-- Extra dev login: agent@leasing.local / Agent#2026 (AGENT role, linked to agent "Sokha Chan").

INSERT INTO owner (full_name, email, phone, address) VALUES
    ('Dara Vann',            'dara.vann@example.com', '+855 12 111 222', '12 Street 51, Phnom Penh'),
    ('Mey Lin Holdings',     'office@meylin.example', '+855 23 333 444', '88 Norodom Blvd, Phnom Penh'),
    ('O''Brien & Sons',      NULL,                    NULL,              NULL),
    ('Chhorvy Pich',         'chhorvy@example.com',   '+855 97 555 666', 'Siem Reap');

INSERT INTO agent (full_name, email, phone, license_no) VALUES
    ('Sokha Chan',   'sokha@leasing.local',  '+855 11 700 001', 'LIC-1001'),
    ('Rithy Nhem',   'rithy@leasing.local',  '+855 11 700 002', 'LIC-1002'),
    ('Agent Without Account', NULL,          NULL,              'LIC-1003');

INSERT INTO tenant (full_name, email, phone, national_id) VALUES
    ('Vanna Keo',        'vanna.keo@example.com', '+855 10 800 001', 'ID-100001'),
    ('Linh Tran',        'linh.tran@example.com', '+855 10 800 002', 'PP-N1234567'),
    ('Émilie Dupont',    'emilie@example.com',    NULL,              NULL),
    ('Sopheak Heng',     NULL,                    '+855 10 800 004', 'ID-100004'),
    ('Tenant Without Lease', 'nolease@example.com', NULL,           NULL);

INSERT INTO property (code, title, address, city, bedrooms, bathrooms, area_sqm, status, property_type_id, owner_id)
SELECT v.code, v.title, v.address, v.city, v.bed, v.bath, v.area, v.status, pt.id, o.id
FROM (VALUES
    ('P-000001', 'Sunny 2-bedroom apartment',     '12 Street 51',        'Phnom Penh', 2, 1, 68.50, 'AVAILABLE',   'Apartment', 'Dara Vann'),
    ('P-000002', 'Riverside villa',               '5 Sisowath Quay',     'Phnom Penh', 5, 4, 320.00,'AVAILABLE',   'Villa',     'Mey Lin Holdings'),
    ('P-000003', 'Studio near the market',        '9 Street 63',         'Phnom Penh', 0, 1, 24.00, 'AVAILABLE',   'Studio',    'Dara Vann'),
    ('P-000004', 'Corner shop, ground floor',     '77 Norodom Blvd',     'Phnom Penh', 0, 1, 45.00, 'AVAILABLE',   'Shop',      'Mey Lin Holdings'),
    ('P-000005', 'Family house with garden',      '31 Wat Bo Road',      'Siem Reap',  3, 2, 140.00,'AVAILABLE',   'House',     'Chhorvy Pich'),
    ('P-000006', 'Office floor (under repair)',   '2 Mao Tse Toung Blvd','Phnom Penh', 0, 2, NULL,   'MAINTENANCE', 'Office',    'O''Brien & Sons'),
    ('P-000007', 'Vacant apartment, never leased','14 Street 51',        'Phnom Penh', 1, 1, 40.00, 'AVAILABLE',   'Apartment', 'Dara Vann'),
    ('P-000008', 'Apartment with only a draft',   '16 Street 51',        'Phnom Penh', 2, 2, 72.25, 'AVAILABLE',   'Apartment', 'Chhorvy Pich')
) AS v(code, title, address, city, bed, bath, area, status, ptype, owner)
JOIN property_type pt ON pt.name = v.ptype
JOIN owner o ON o.full_name = v.owner;

-- Leases. Today in the sample is around the end of 2026.
--  P-000001: expired, then adjacent active lease (start the day after the old end, BR-3 allows it).
--  P-000002: active, ending soon.  P-000003: terminated early + a later cancelled draft.
--  P-000004: active, long.  P-000005: active lease plus a DRAFT that overlaps it (drafts may overlap).
--  P-000008: only a draft.  P-000006 (maintenance) and P-000007 have no lease.
INSERT INTO lease (lease_no, start_date, end_date, monthly_rent, deposit, status, property_id, tenant_id, agent_id)
SELECT 'L-' || lpad(nextval('lease_no_seq')::text, 6, '0'), v.s, v.e, v.rent, v.dep, v.status, p.id, t.id, a.id
FROM (VALUES
    ('P-000001', 'Vanna Keo',     'Sokha Chan', DATE '2025-01-01', DATE '2025-12-31', 450.00,  450.00,  'EXPIRED'),
    ('P-000001', 'Vanna Keo',     'Sokha Chan', DATE '2026-01-01', DATE '2026-12-31', 480.00,  480.00,  'ACTIVE'),
    ('P-000002', 'Linh Tran',     'Rithy Nhem', DATE '2026-02-01', DATE '2027-01-14', 2500.00, 5000.00, 'ACTIVE'),
    ('P-000003', 'Sopheak Heng',  'Sokha Chan', DATE '2026-03-01', DATE '2027-02-28', 200.00,  0.00,    'TERMINATED'),
    ('P-000003', 'Émilie Dupont', 'Rithy Nhem', DATE '2026-10-01', DATE '2027-09-30', 210.00,  210.00,  'CANCELLED'),
    ('P-000004', 'Émilie Dupont', 'Sokha Chan', DATE '2026-06-01', DATE '2029-05-31', 900.00,  1800.00, 'ACTIVE'),
    ('P-000005', 'Linh Tran',     'Rithy Nhem', DATE '2026-07-01', DATE '2027-06-30', 650.00,  1300.00, 'ACTIVE'),
    ('P-000005', 'Sopheak Heng',  'Rithy Nhem', DATE '2026-09-01', DATE '2027-08-31', 660.00,  660.00,  'DRAFT'),
    ('P-000008', 'Vanna Keo',     'Agent Without Account', DATE '2027-01-01', DATE '2027-12-31', 500.00, 500.00, 'DRAFT')
) AS v(pcode, tenant, agent, s, e, rent, dep, status)
JOIN property p ON p.code = v.pcode
JOIN tenant t ON t.full_name = v.tenant
JOIN agent a ON a.full_name = v.agent;

-- Payments. Some leases are paid up, one is partly paid, one has nothing paid.
INSERT INTO payment (payment_no, lease_id, payment_date, period_month, amount, method, note)
SELECT 'P-' || lpad(nextval('payment_no_seq')::text, 6, '0'), l.id, v.pdate, v.pmonth, v.amount, v.method, v.note
FROM (VALUES
    ('P-000001', 'EXPIRED', DATE '2025-01-03', DATE '2025-01-01', 450.00,  'CASH',           'First month, 2025'),
    ('P-000001', 'EXPIRED', DATE '2025-02-02', DATE '2025-02-01', 450.00,  'BANK_TRANSFER',  NULL),
    ('P-000001', 'ACTIVE',  DATE '2026-01-02', DATE '2026-01-01', 480.00,  'BANK_TRANSFER',  NULL),
    ('P-000001', 'ACTIVE',  DATE '2026-02-02', DATE '2026-02-01', 480.00,  'BANK_TRANSFER',  NULL),
    ('P-000001', 'ACTIVE',  DATE '2026-03-05', DATE '2026-03-01', 240.00,  'CASH',           'Half paid, balance promised'),
    ('P-000001', 'ACTIVE',  DATE '2026-03-20', DATE '2026-03-01', 240.00,  'CASH',           'Balance of March'),
    ('P-000002', 'ACTIVE',  DATE '2026-02-01', DATE '2026-02-01', 2500.00, 'BANK_TRANSFER',  NULL),
    ('P-000002', 'ACTIVE',  DATE '2026-03-01', DATE '2026-03-01', 2500.00, 'CARD',           NULL),
    ('P-000002', 'ACTIVE',  DATE '2026-04-01', DATE '2026-04-01', 2500.00, 'MOBILE_PAYMENT', NULL),
    ('P-000003', 'TERMINATED', DATE '2026-03-01', DATE '2026-03-01', 200.00, 'CASH',         'Only month paid before termination'),
    ('P-000004', 'ACTIVE',  DATE '2026-06-01', DATE '2026-06-01', 900.00,  'BANK_TRANSFER',  NULL),
    ('P-000004', 'ACTIVE',  DATE '2026-07-01', DATE '2026-07-01', 900.00,  'BANK_TRANSFER',  NULL)
) AS v(pcode, lstatus, pdate, pmonth, amount, method, note)
JOIN property p ON p.code = v.pcode
JOIN lease l ON l.property_id = p.id AND l.status = v.lstatus;

-- AGENT dev login, linked to agent "Sokha Chan" (sees only that agent's leases and payments).
INSERT INTO app_user (email, password_hash, full_name, agent_id)
SELECT 'agent@leasing.local', '$2a$10$1YNucN8B6VmZwCKMcUS7PuO4RP/FZO.dgWWmrC6vxefIoPH3kgrVW', 'Dev Agent', a.id
FROM agent a WHERE a.full_name = 'Sokha Chan';

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON r.name = 'AGENT' WHERE u.email = 'agent@leasing.local';
