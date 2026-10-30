# Ejecutar la misma version en otra laptop

La rama del proyecto se llama `rama-bryan`. El codigo, las validaciones,
las pantallas y las imagenes del catalogo se comparten por Git. Los productos,
usuarios, operaciones y fotos cargadas se guardan en PostgreSQL remoto (Neon).
No hace falta copiarlos a una base local: ambas computadoras deben usar la
misma conexion y tener acceso a internet.

## En la computadora actual

Ejecuta desde la raiz del proyecto:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/Preparar-Laptop.ps1
```

Se genera un ZIP privado dentro de `.datos-locales/` con `.env.local`, el
listado de cuentas si existe y la identificacion del commit. Transfiere ese
ZIP a tu laptop de forma privada. Contiene contrasenas reales: no lo subas
a GitHub. No contiene una copia ni un respaldo de la base de datos.

## En la laptop (Windows)

1. Instala un JDK 26 y Git. Verifica `java -version`.
2. Clona el mismo repositorio y selecciona la rama:

   ```powershell
   git clone --branch rama-bryan https://github.com/davichone/app-bulcartech.git
   cd app-bulcartech
   ```

   Si ya lo clonaste, guarda tus cambios pendientes antes de ejecutar:

   ```powershell
   git switch rama-bryan
   git pull --ff-only origin rama-bryan
   ```

3. Extrae el ZIP privado en la raiz del proyecto. `.env.local` debe quedar
   al lado de `pom.xml`, no dentro de otra subcarpeta. Si ya existe una
   configuracion en la laptop, guardala antes de reemplazarla.
4. Comprueba que `git rev-parse HEAD` coincida con el commit indicado en
   `VERSION-ORIGEN.txt` del ZIP para ejecutar exactamente el mismo codigo.
5. Revisa que la laptop no tenga variables `DB_URL`, `DB_USERNAME`,
   `DB_PASSWORD` o `SPRING_DATASOURCE_*` distintas: las variables de entorno
   pueden reemplazar la configuracion del archivo.
6. Ejecuta desde esa carpeta:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

7. Abre http://localhost:8080 (o el puerto configurado en `.env.local`).
   Utiliza una cuenta activa registrada en la base remota. El TSV es solo
   una referencia privada: no crea usuarios ni cambia sus contrasenas.

Maven descarga las dependencias la primera vez. No necesitas instalar
PostgreSQL local ni Docker para usar la base remota actual.

## Que se comparte

| Elemento | Procedencia |
|---|---|
| Validaciones, servicios, vistas y permisos | Codigo actualizado de `rama-bryan` |
| Imagenes del catalogo | `src/main/resources/static/img/productos/`, incluido en Git |
| Productos, usuarios y operaciones | Base PostgreSQL indicada por `DB_URL` |
| Fotos cargadas en formularios | Tabla `inventario.producto_imagenes` de esa base |
| Conexion y claves de integraciones | `.env.local` privado |

La laptop no tendra una copia aislada: cualquier alta, cambio o eliminacion
se realiza sobre la misma base remota. El uso de la rama no cambia por si
solo la version desplegada en el dominio academico.

Si faltan datos, comprueba primero la rama, el commit, la base conectada y
los permisos del usuario. Si aparece un rechazo de conexion a `localhost:5432`,
la laptop no esta usando la conexion remota esperada.
