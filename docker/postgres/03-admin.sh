#!/bin/sh
set -eu

if [ "${#ADMIN_PASSWORD}" -lt 12 ]; then
    echo 'ADMIN_PASSWORD debe tener al menos 12 caracteres.' >&2
    exit 1
fi

# El entrypoint ejecuta o carga este archivo solo al inicializar un volumen vacio.
# Las variables se leen dentro de psql; sus valores no se interpolan como SQL.
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
\getenv admin_username ADMIN_USERNAME
\getenv admin_password ADMIN_PASSWORD
CREATE EXTENSION IF NOT EXISTS pgcrypto;
INSERT INTO seguridad.roles (nombre, descripcion)
VALUES ('ADMIN', 'Administrador') ON CONFLICT DO NOTHING;
INSERT INTO seguridad.usuarios (username, password_hash, role_id, activo)
SELECT :'admin_username', crypt(:'admin_password', gen_salt('bf', 10)), id, true
FROM seguridad.roles WHERE nombre = 'ADMIN';
CREATE DATABASE bulcartech_test;
SQL
