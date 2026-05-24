INSERT INTO users (
    name,
    email,
    phone,
    birth_date,
    password_hash,
    user_status
)
SELECT
    'Demo Admin',
    'admin@example.com',
    '010-0000-0000',
    '1990-01-01',
    '$2a$10$tYtJnRNC2BzX8m0rvILzJ.IH3XbpnKB3B8BlFFIprkrwKCi/UerYy',
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1
    FROM users
    WHERE email = 'admin@example.com'
);

INSERT IGNORE INTO user_roles (user_id, role)
SELECT user_id, 'ADMIN'
FROM users
WHERE email = 'admin@example.com';
