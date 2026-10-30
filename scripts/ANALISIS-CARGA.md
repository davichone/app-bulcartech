# Carga de datos para los modulos

Analisis basado en `docker/postgres/01-schema.sql`, los formularios DTO y
los servicios del repositorio. No se consulto una base remota. Se interpreta
la solicitud como crear datos ficticios completos para probar los modulos;
no se sustituyen campos vacios de registros reales con valores inventados.

## Relaciones y campos necesarios

| Modulo | Tablas | Datos necesarios para una operacion completa |
| --- | --- | --- |
| Catalogos | general.empresas, almacenes, unidades_medida; inventario.categorias_producto, productos | Empresa del almacen; codigo, nombre, categoria y unidad del producto |
| Terceros | terceros.personas, clientes, proveedores, empleados; rrhh.cargos | Documento y nombre de persona; relacion cliente/proveedor/empleado; cargo y sueldo del empleado |
| Extraccion | extraccion.registros_extraccion, extraccion_detalle | Cantera, almacen destino, fecha, productos y cantidades positivas; el ejemplo agrega operador, maquina y observaciones |
| Produccion | produccion.registros_produccion, produccion_detalle, produccion_consumo | Almacen, fecha, horas, producto terminado, unidades buenas/rechazadas e insumos consumidos; el ejemplo agrega responsable y motivo de rechazo |
| Ventas | comercial.ventas, venta_detalle | Cliente, almacen, fecha, comprobante, forma de pago, productos, cantidades y precios; cuenta para contado y vencimiento para credito al confirmar |
| Compras | comercial.compras, compra_detalle | Proveedor, almacen destino, fecha, comprobante, forma de pago y detalles; recepcion para ingresar stock |
| Inventario | inventario.stock_almacen, kardex_inventario, tipos_movimiento_inventario | Entradas y salidas ligadas a las operaciones; transferencias, devoluciones y ajustes pasan por sus servicios |
| Finanzas | finanzas.cuentas_financieras, movimientos_caja_bancos, cuentas_por_cobrar, cuentas_por_pagar, gastos, gasto_detalle | Cuenta, moneda, fecha, importe y referencia; credito genera deuda, contado genera movimiento de dinero |

Los servicios calculan codigos, impuestos, totales, estados, stock y saldos.
Insertar solo las cabeceras por SQL dejaria los modulos incompletos.
Por eso el script PowerShell ejecuta `CargarOperaciones.java`, que ya existe
en el proyecto y usa los formularios y servicios de negocio.

## Ejecucion en PowerShell

Requiere JDK 26, dependencias Maven, el esquema local instalado y un usuario
`admin` activo. Define las credenciales locales en tu terminal sin guardarlas
en Git:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/bulcartech'
$env:SPRING_DATASOURCE_USERNAME = 'TU_USUARIO_LOCAL'
$env:SPRING_DATASOURCE_PASSWORD = 'TU_CLAVE_LOCAL'

# Validar todas las operaciones y revertirlas al terminar:
.\scripts\Cargar-DatosDemo.ps1

# Guardar los datos ficticios:
.\scripts\Cargar-DatosDemo.ps1 -Aplicar
```

Si el JDK esta en otra carpeta, agrega `-JavaHome 'C:\ruta\jdk-26'`.
La conexion predeterminada del proyecto apunta a Neon; el ejecutor exige
una URL local explicita y el cargador rechaza otras conexiones.

## Alcance y comprobaciones

Genera 3 almacenes, 9 productos operativos, 12 clientes, 6 proveedores,
8 empleados, maquinaria, 10 compras, 9 extracciones, 12 producciones,
15 ventas y 7 gastos, ademas de transferencias, devoluciones, ajustes y abonos.
Reutiliza productos por codigo y se detiene si existen los almacenes de demo.
No es una migracion para reparar datos previos ni carga planillas, alquileres
o pagos de pasarela. No completa campos opcionales sin sentido para la operacion.

Antes de confirmar comprueba stock no negativo, concordancia con kardex y
saldos financieros. Con `-Aplicar` escribe `.datos-locales/operaciones-cargadas.tsv`.
La simulacion revierte las operaciones, pero PostgreSQL puede consumir numeros
de secuencia, y los inicializadores de Spring pueden ejecutarse al arrancar.
Usa una base local de pruebas y respalda sus datos antes de aplicar.
