# Roles derivados del documento de BulcarTech

La referencia es `avance_codigo (6).docx`. El Word describe actores y tareas en
Ventas, Produccion y Extraccion, pero no contiene una matriz formal de permisos.
La siguiente matriz es la decision de implementacion que traduce esas tareas.
Se aplica en `rama-bryan`; no se modifican `main` ni `rama-academico`.

| Rol | Permisos operativos |
| --- | --- |
| SECRETARIA | Consultar stock; registrar, editar, emitir y anular ventas pendientes; generar enlaces de pago; consultar pagos; gestionar clientes. |
| JEFE_VENTAS | Lo anterior, mas Kardex, devoluciones y anulacion de ventas confirmadas. |
| JEFE_ALMACEN / ALMACENERO | Consultar stock y Kardex; gestionar productos, ajustes y transferencias de inventario. |
| ENCARGADO_PLANTA / PERSONAL_PLANTA | Consultar stock y Kardex; consultar y registrar produccion, rechazos y consumos. |
| ASISTENTE_CANTERA | Consultar stock y Kardex; consultar y registrar extraccion. |
| GERENTE | Panel gerencial y consulta comercial, produccion y extraccion; supervision de devoluciones y anulaciones confirmadas; compras, proveedores y finanzas. No registra produccion ni extraccion. |
| ADMINISTRACION | Panel, consulta de operaciones, compras, proveedores, clientes y finanzas. No registra produccion ni extraccion ni supervisa anulaciones comerciales. |
| ADMIN | Todos los modulos y asignacion de roles a usuarios. No asigna ni modifica el nivel DEVELOPER. |
| DEVELOPER | Todos los permisos, incluida la administracion del nivel DEVELOPER. |
| USER, usuario sin rol o rol desconocido | Sin permisos operativos; acceso a la pagina de acceso pendiente y cierre de sesion. |

La secretaria participa en el flujo digital de venta descrito en el Word, donde
el sistema valida existencias, genera el comprobante y registra el Kardex. Las
devoluciones y anulaciones confirmadas se reservan para supervision. El panel
global incluye informacion financiera, por lo que se reserva a gerencia y
administracion; el jefe de ventas inicia en el modulo comercial.

## Implementacion

- `BusinessRole` define nombres, etiquetas y alias de nombres existentes, por
  ejemplo Administrador, Administracion y Jefe de Almacen con espacios o tildes.
- `AccessPolicy` contiene la matriz unica que utiliza el servidor y la interfaz.
- `SecurityConfig` protege las rutas reales, incluidos los POST con token CSRF
  valido. Las rutas no declaradas se deniegan. Salud y los retornos publicos de
  pagos se conservan; el webhook mantiene validacion de firma y su excepcion CSRF.
- El login dirige a ventas, inventario, produccion o extraccion segun el rol.
  Los roles sin acceso reciben una pagina explicativa. Un acceso denegado devuelve
  HTTP 403 con un enlace al inicio permitido.
- El menu muestra solo los modulos autorizados, el usuario y su rol. Las vistas
  de consulta ocultan los formularios y botones de escritura correspondientes.
- La pantalla `/administracion/usuarios` permite asignar roles a usuarios
  existentes. Se valida el rol del operador tambien en el servicio, se impide
  quitarse el propio acceso administrativo y se reserva DEVELOPER al desarrollador.
- Tras confirmar el cambio en la base de datos, se invalidan las sesiones del
  usuario afectado. Debe autenticarse nuevamente para cargar sus nuevos permisos.

## Catalogo y usuarios existentes

Al iniciar, `RoleCatalogInitializer` agrega los roles canonicos faltantes a
`seguridad.roles`. No crea usuarios, no cambia contrasenas, no reasigna usuarios
ni modifica los registros de rol que ya existen. Los alias mantienen compatibles
los nombres habituales de los roles anteriores. Los nombres no reconocidos
requieren que un administrador asigne un rol del catalogo; no reciben permisos
por defecto.

Se conserva el modelo actual: cada usuario tiene un solo rol mediante
`seguridad.usuarios.role_id`. Las capacidades operativas son las del modulo para
la empresa, no permisos por registro o por almacen. Las validaciones de negocio
y las transacciones existentes se conservan, incluido el rechazo de stock negativo.

## Validacion

82 pruebas aprobadas: matriz, roles anteriores y alias, denegaciones por URL y
POST con CSRF, entradas por rol, catalogo sin creacion de usuarios, navegacion,
consulta sin formularios de escritura y protecciones al reasignar roles.

Chrome sobre H2 verifico los inicios de secretaria, almacen, planta, cantera y
usuario sin permisos, consulta de gerencia sin formularios de registro y cambio
real de rol desde administracion, con cierre de la sesion anterior y nuevos
permisos al autenticarse. No se efectuaron pagos ni se reasignaron usuarios reales
durante esas pruebas. Las consultas del panel financiero especificas de PostgreSQL
se mantienen fuera de esa vista previa H2.
