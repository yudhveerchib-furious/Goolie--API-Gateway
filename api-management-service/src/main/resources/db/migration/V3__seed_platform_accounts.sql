INSERT INTO management_users (
    organization_id,
    role_id,
    username,
    password_hash,
    enabled,
    created_at,
    updated_at
)
SELECT
    NULL,
    roles.id,
    'platform-admin',
    '$2y$10$E/0aav/8upXkz0Qjvswrx.19qy/DkCLjpmBCfZZpLIDCo.SZnNyb0',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM roles
WHERE roles.name = 'PLATFORM_ADMIN';

INSERT INTO management_users (
    organization_id,
    role_id,
    username,
    password_hash,
    enabled,
    created_at,
    updated_at
)
SELECT
    NULL,
    roles.id,
    'gateway-service',
    '$2y$10$kqkqKYK3zLNzLV540bZbee68JvjRjy79J6kATSfD0grUXKD6jxOO',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM roles
WHERE roles.name = 'GATEWAY_SERVICE';