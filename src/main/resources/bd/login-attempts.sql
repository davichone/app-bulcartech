-- Registro persistente de intentos de acceso usado por LoginAttemptService.
-- Se ejecuta al iniciar la aplicacion; conserva los registros existentes.
CREATE SCHEMA IF NOT EXISTS seguridad;

CREATE TABLE IF NOT EXISTS seguridad.login_attempts (
    client_key varchar(64) PRIMARY KEY,
    attempts integer NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    first_attempt_at timestamp with time zone NOT NULL,
    blocked_until timestamp with time zone,
    expires_at timestamp with time zone NOT NULL
);

CREATE INDEX IF NOT EXISTS login_attempts_expires_at_idx
    ON seguridad.login_attempts (expires_at);
