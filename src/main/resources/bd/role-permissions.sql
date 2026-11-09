CREATE TABLE IF NOT EXISTS seguridad.role_access_settings (
    role_id BIGINT PRIMARY KEY REFERENCES seguridad.roles(id) ON DELETE CASCADE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS seguridad.role_permissions (
    role_id BIGINT NOT NULL REFERENCES seguridad.role_access_settings(role_id) ON DELETE CASCADE,
    permission VARCHAR(60) NOT NULL,
    PRIMARY KEY (role_id, permission)
);
