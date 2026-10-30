# PostgreSQL en local

La aplicacion y las pruebas usan exclusivamente PostgreSQL.

## Aplicacion

Iniciar PostgreSQL en `localhost:5432`. La base `bulcartech` debe tener
el esquema de la aplicacion: el arranque usa `ddl-auto=validate`.

Configurar en `.env.local` (no publicar las credenciales):

```properties
DB_URL=jdbc:postgresql://localhost:5432/bulcartech
DB_USERNAME=postgres
DB_PASSWORD=tu_clave
```

Ejecutar `./mvnw.cmd spring-boot:run` y abrir http://localhost:8080.

## Pruebas

Crear una base separada en PostgreSQL:

```sql
CREATE DATABASE bulcartech_test;
```

Configurar en `.env.local`:

```properties
TEST_DB_URL=jdbc:postgresql://localhost:5432/bulcartech_test
TEST_DB_USERNAME=postgres
TEST_DB_PASSWORD=tu_clave
```

Ejecutar `./mvnw.cmd test`.

La base de pruebas debe ser exclusiva para pruebas: Hibernate crea y elimina
tablas mediante `create-drop`. Nunca configurar `TEST_DB_URL` con la base
de la aplicacion o una base con datos que deban conservarse.
