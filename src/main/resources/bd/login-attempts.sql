CREATE TABLE IF NOT EXISTS seguridad.login_attempts (
    client_key VARCHAR(64) PRIMARY KEY,
    attempts INTEGER NOT NULL,
    first_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL,
    blocked_until TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX IF NOT EXISTS login_attempts_expiry_idx ON seguridad.login_attempts(expires_at);
