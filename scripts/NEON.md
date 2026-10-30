# Crear Bulcartech en Neon

## Preparar el SQL

Desde la terminal de VS Code, en la raiz del proyecto:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/Preparar-Neon.ps1
```

Genera un archivo privado `.datos-locales/neon/bulcartech-neon-completo-*.sql`
con la estructura actual, funciones, indices, secuencias, roles, cuentas,
productos, fotos subidas y todas las operaciones de la base local.
Las imagenes del catalogo incluidas en `src/main/resources/static/img/` siguen
formando parte de la aplicacion; no necesitan copiarse a PostgreSQL.
Los bloqueos temporales de inicio de sesion se omiten.
No modifica la base local ni ejecuta acciones en Neon.

Para empezar sin clientes ni operaciones, conservando los catalogos basicos
y solo la cuenta `admin` con su clave actual:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/Preparar-Neon.ps1 -SoloEstructura
```

Requiere PostgreSQL 17 instalado localmente y
`.credenciales-locales/postgres-password.txt`. Si las herramientas estan en
otra carpeta, especificar `-PgBin 'C:\ruta\a\bin'`.

## Ejecutarlo en Neon

1. Crea un proyecto o una base vacia en Neon con PostgreSQL 17 o posterior.
2. En el **SQL Editor**, selecciona la rama y la base de destino.
3. Abre el `.sql` generado, copia **todo** su contenido, pegalo y ejecutalo completo.
4. Comprueba que finalice sin errores. El script rechaza una base que ya tenga
   esquemas de Bulcartech y usa una transaccion para evitar una carga parcial.

El script instala el contenido dentro de una base creada en Neon; no incluye
`CREATE DATABASE`, `CREATE ROLE` de PostgreSQL ni cambios de propietario.
Los roles de negocio (`ADMIN`, `ALMACENERO`, etc.) son filas de las tablas
de la aplicacion, independientes del usuario de conexion de Neon.

Tambien puedes importarlo con `psql`, usando la conexion **directa** de Neon:

```powershell
$env:PGHOST = 'ep-TU-ENDPOINT.REGION.aws.neon.tech'
$env:PGPORT = '5432'
$env:PGDATABASE = 'neondb'
$env:PGUSER = 'neondb_owner'
$env:PGSSLMODE = 'require'
& 'C:\Program Files\PostgreSQL\17\bin\psql.exe' -X -W -v ON_ERROR_STOP=1 -f '.datos-locales/neon/ARCHIVO-GENERADO.sql'
```

`-W` pide la contrasena de Neon sin guardarla en el comando. Usa el host,
usuario y base de **Connect** en tu proyecto; son ejemplos, no valores reales.

## Conectar la aplicacion

En `.env.local`, reemplaza solo la conexion de base de datos con los datos de Neon:

```properties
DB_URL=jdbc:postgresql://ep-TU-ENDPOINT.REGION.aws.neon.tech:5432/neondb?sslmode=require
DB_USERNAME=neondb_owner
DB_PASSWORD=TU_CLAVE_DE_NEON
```

Reinicia el proyecto con `./mvnw.cmd spring-boot:run`.
En el modo completo las cuentas conservan las mismas claves de los archivos
`.credenciales-locales/`. El SQL contiene hashes, no contrasenas en texto plano.
No publiques el archivo generado: incluye los datos y accesos de la instalacion.

La exportacion no incluye claves de Mercado Pago ni Factiliza; esas integraciones
se configuran por separado mediante las variables de entorno existentes.

Referencias oficiales: [importar con pg_dump y psql](https://neon.com/docs/import/migrate-from-postgres),
[SQL Editor de Neon](https://neon.com/docs/get-started/query-with-neon-sql-editor).
