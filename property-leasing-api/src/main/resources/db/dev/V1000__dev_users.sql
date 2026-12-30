-- DEV ONLY (profile dev adds classpath:db/dev). Known passwords for local testing, see README.
-- admin@leasing.local / Admin#2026, manager@leasing.local / Manager#2026, viewer@leasing.local / Viewer#2026
INSERT INTO app_user (email, password_hash, full_name) VALUES
    ('admin@leasing.local',   '$2a$10$Um8/gMrRKe07enhWab7Xa.8QMogW7MDGCwOH6Ny9M5Tfbe3NLo5.G', 'Dev Admin'),
    ('manager@leasing.local', '$2a$10$8kGso7QHtrHm8gSlESBVWea39U2DWebsl89jsZpf/kYAS9zPOBYwm', 'Dev Manager'),
    ('viewer@leasing.local',  '$2a$10$a4wTZ1WpKFxs.TFevY1k5.fOZcKKAV5j1MpoG1CLV9O8aZnYWEQeu', 'Dev Viewer');

INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON
    (u.email = 'admin@leasing.local' AND r.name = 'ADMIN') OR
    (u.email = 'manager@leasing.local' AND r.name = 'MANAGER') OR
    (u.email = 'viewer@leasing.local' AND r.name = 'VIEWER');
