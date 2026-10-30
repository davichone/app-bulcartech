# PostgreSQL sin Docker

La opcion recomendada para una instalacion nueva es Docker, descrita en
[README.md](README.md). Estos pasos son para quien ya tiene Java 26,
PostgreSQL 17 o superior y `psql` instalados.

## Preparar una base nueva

Desde `psql`, conectado como un usuario con permiso para crear bases:

```sql
CREATE DATABASE bulcartech;
CREATE DATABASE bulcartech_test;
```

Desde la carpeta del proyecto, carga el esquema y la migracion de dashboard:

```sh
psql -h localhost -U postgres -d bulcartech -v ON_ERROR_STOP=1 -f docker/postgres/01-schema.sql
psql -h localhost -U postgres -d bulcartech -v ON_ERROR_STOP=1 -f src/main/resources/bd/migracion_dashboard_resumen.sql
```

Estos scripts son para una base nueva, sin datos. Para crear el primer
administrador, abre `psql -h localhost -U postgres -d bulcartech` y ejecuta:

```sql
\prompt 'Usuario administrador: ' admin_username
\prompt 'Contrasena nueva (minimo 12 caracteres): ' admin_password
CREATE EXTENSION IF NOT EXISTS pgcrypto;
INSERT INTO seguridad.roles (nombre, descripcion) VALUES ('ADMIN', 'Administrador');
INSERT INTO seguridad.usuarios (username, password_hash, role_id, activo)
SELECT :'admin_username', crypt(:'admin_password', gen_salt('bf', 10)), id, true
FROM seguridad.roles WHERE nombre = 'ADMIN';
\unset admin_password
```

El prompt de `psql` muestra lo que escribes; usa una terminal privada.

## Configurar y arrancar

Crea `.env.local` con tus credenciales:

```properties
DB_URL=jdbc:postgresql://localhost:5432/bulcartech
DB_USERNAME=postgres
DB_PASSWORD=tu_clave_postgres
TEST_DB_URL=jdbc:postgresql://localhost:5432/bulcartech_test
TEST_DB_USERNAME=postgres
TEST_DB_PASSWORD=tu_clave_postgres
```

En Windows ejecuta `./mvnw.cmd spring-boot:run`; en Linux/macOS,
`sh mvnw spring-boot:run`. Abre http://localhost:8080.

Para las pruebas usa `./mvnw.cmd test` o `sh mvnw test`.
La base de pruebas debe ser exclusiva: Hibernate crea y elimina tablas
mediante `create-drop`. Nunca uses la base de la aplicacion en `TEST_DB_URL`.

Si `.env.local` ya existia, revisa su `DB_URL`: puede apuntar a un servidor
remoto. La instalacion Docker usa su propia configuracion y no copia ese
archivo a la imagen.
