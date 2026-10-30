# Bulcartech

## Ejecutar esta misma version en otra laptop

Para conservar los mismos productos, fotos cargadas, usuarios y operaciones,
usa `rama-bryan` actualizada y la misma base remota de Neon. No crees una base
vacia con Docker para este caso. Sigue [COMO-EJECUTAR-EN-LAPTOP.md](COMO-EJECUTAR-EN-LAPTOP.md).

La configuracion privada se transfiere por separado; no se publica en Git.
Las opciones siguientes permiten crear una instalacion independiente.

Sistema de inventario con Java 26, Spring Boot y PostgreSQL. Puedes clonar
el repositorio y ejecutar tu propia instalacion sin acceder a la base de datos
del autor. No se necesita una cuenta en Neon.

## Ejecutar con Docker

Requisito: Docker con Docker Compose y acceso a internet para descargar las
imagenes y dependencias durante la primera compilacion.

1. Clona este repositorio y abre una terminal en su carpeta.
2. Copia `.env.docker.example` a `.env.docker`:

   ```powershell
   Copy-Item .env.docker.example .env.docker
   ```

   En Linux/macOS: `cp .env.docker.example .env.docker`.

3. Edita `.env.docker`: completa `POSTGRES_PASSWORD` y `ADMIN_PASSWORD`
   con contrasenas propias. La del administrador debe tener al menos 12
   caracteres. Puedes cambiar `ADMIN_USERNAME` y `APP_PORT`.
4. Compila e inicia:

   ```sh
   docker compose --env-file .env.docker up --build -d
   ```

5. Abre http://localhost:8080 e ingresa con el usuario y la contrasena
   que elegiste. Si cambiaste `APP_PORT`, usa ese puerto en el navegador.

Docker crea PostgreSQL, el esquema sin datos personales, la cuenta inicial
y una base separada `bulcartech_test`. Los datos se conservan en el volumen
`postgres_data`. La cuenta inicial se crea solo la primera vez; editar
`ADMIN_PASSWORD` despues no cambia la contrasena de una cuenta existente.

Para ver el estado y los registros:

```sh
docker compose --env-file .env.docker ps
docker compose --env-file .env.docker logs --tail=100 app db
```

Para detener sin borrar los datos:

```sh
docker compose --env-file .env.docker down
```

Esta instalacion comienza sin productos, clientes ni operaciones. Las
integraciones de Mercado Pago y Factiliza requieren credenciales propias
para utilizar sus funciones. Los archivos `.env.local`, `.env.docker` y
`.credenciales-locales/` son privados y no deben publicarse en Git.

## Ejecutar sin Docker y probar

Consulta [POSTGRESQL-LOCAL.md](POSTGRESQL-LOCAL.md). Requiere Java 26 y
PostgreSQL con el esquema inicial cargado. El wrapper Maven esta incluido.

## Acceso desde internet

Compartir el repositorio permite instalar una copia. Para que cualquiera
entre desde un enlace sin instalar nada, hay que desplegar la aplicacion
en un servidor con PostgreSQL, configurar HTTPS y su direccion publica.
El repositorio incluye un `Dockerfile` para ese despliegue. Este proyecto
no queda alojado en internet por subir el codigo a Git.
