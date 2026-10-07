# Resúmenes persistentes del dashboard

## Diseño implementado

- `reportes.dashboard_mensual`: una fila por mes; importes base, volumen M3, producción y conteos.
- `reportes.dashboard_financiero`: una fila con los saldos y deudas actuales, independiente del filtro mensual.
- `reportes.dashboard_pendientes`: avisos persistentes de los cambios; periodo NULL significa finanzas actuales.

Los triggers insertan avisos dentro de la misma transacción del movimiento. Si se revierte el movimiento,
también se revierte su aviso. Spring empieza a procesarlos 5 segundos después de iniciar la programación,
y vuelve a intentarlo 60 segundos después de terminar cada lote. Procesa primero finanzas,
después el mes actual y anterior, y hasta 12 meses pendientes por pasada.
Son valores configurables; el intervalo no es una garantía de actualización en 60 segundos si hay una carga grande.

Spring llama a las funciones SQL de recálculo; los triggers no ejecutan agregaciones.
Cada resumen se actualiza en una transacción independiente con límite de 45 segundos.
Cada cálculo agrega sus KPI en una sola sentencia SQL para tener una fotografía coherente.
Un bloqueo advisory de transacción coordina varias instancias y se libera al confirmar, revertir o perder la conexión.
La lectura normal del dashboard obtiene el mes seleccionado, el anterior y finanzas en una consulta SQL.

La cola usa IDs individuales de eventos. El cálculo captura los avisos visibles antes de agregar y
borra exclusivamente esos IDs después de guardar el resumen, en la misma transacción.
Un aviso nuevo o todavía sin confirmar permanece para otra pasada. Los IDs no se usan como cursor:
las transacciones pueden confirmar en un orden distinto al de sus IDs.

## Tablas que invalidan los resúmenes

| Cambio | Resumen afectado |
| --- | --- |
| Venta/compra: inserción, modificación o eliminación | Mes antiguo y nuevo; si cambia el estado, también los meses de sus devoluciones |
| Devolución de venta/compra | Mes antiguo y nuevo de la devolución |
| Movimiento de caja/banco | Mes antiguo y nuevo; el cálculo excluye transferencias internas |
| Cabecera de producción/extracción | Mes antiguo y nuevo |
| Detalle de producción/extracción | Mes de la cabecera antigua y nueva |
| Unidad del producto o código de unidad | Meses de las extracciones que usan ese catálogo |
| Cuenta financiera o cuenta por cobrar/pagar | Finanzas actuales |
| Cambio de día en Lima | Finanzas actuales, aunque no existan avisos |
| TRUNCATE de tablas operativas | Reconstrucción de los meses existentes y financieros |

Se conservan las fórmulas existentes: operaciones confirmadas/recibidas, devoluciones cuyo padre conserva
ese estado, saldo disponible de cuentas activas PEN, deudas pendientes/parciales/vencidas con importe restante
no negativo. Las variaciones, ventas netas, compras netas y flujo neto se derivan de los importes base.
El cálculo directo de respaldo usa una transacción de lectura REPEATABLE READ y la misma fecha de Lima.

Las nuevas extracciones aceptan sólo productos M3 y el formulario muestra esos productos.
El histórico sigue el criterio M3 del dashboard anterior; la auditoría lista datos de otras unidades.
El rediseño conserva el tratamiento de monedas del sistema existente: no introduce conversión de divisas.
Si existen ventas o movimientos en otras monedas, hay que definir esa conversión antes de interpretar su suma como soles.

## Aplicación en la base de datos

Los scripts se prepararon contra `actualizado_hoy.sql`, que contiene estructura, sin registros.
No se aplican automáticamente con Hibernate: se mantiene `ddl-auto=validate`.

1. Ejecutar `src/main/resources/bd/indices_dashboard_resumen.sql` con autocommit. Los índices se crean
   con `CONCURRENTLY`; ese archivo debe ejecutarse fuera de una transacción.
2. Ejecutar completo `src/main/resources/bd/migracion_dashboard_resumen.sql`. En psql usar
   `-v ON_ERROR_STOP=1 -f <ruta_del_archivo>`. El script incluye BEGIN/COMMIT y un lock_timeout de 5 segundos;
   si una tabla está ocupada y falla, revertir la transacción y volver a ejecutar el archivo completo.
   No usar `psql --single-transaction` para el archivo de índices.
3. Desplegar/iniciar la aplicación con `DASHBOARD_RESUMEN_ENABLED=true` (valor predeterminado).
   La migración deja pendiente la carga inicial de todos los meses entre el primero y el último,
   incluidos meses sin movimientos y un mes previo para las variaciones. Se carga por lotes.
4. Revisar los logs `Dashboard:` y la cola. Cuando termine la carga, ejecutar
   `src/main/resources/bd/auditoria_dashboard_resumen.sql`: es de sólo lectura y lista diferencias
   frente a las reglas originales. Durante escrituras concurrentes puede mostrar una diferencia temporal;
   revisar también los avisos pendientes. Las consultas de comparación deben devolver cero diferencias
   con una cola vacía y la fila financiera calculada para el día actual.
5. Consultar el mes actual y un mes anterior en el dashboard. La vista muestra tres fechas de actualización
   (mes, comparación y finanzas) y un aviso si alguno tiene cambios pendientes.

Ejecutar los scripts con el propietario de las tablas y configurar el mismo rol para la aplicación.
Si se utiliza un rol restringido distinto, otorgarle USAGE sobre reportes, acceso a sus tablas/secuencia
y EXECUTE sobre las funciones según su función; los triggers también necesitan insertar en la cola.

## Recuperación y operación

- App apagada: la base sigue guardando los avisos cuando se escriben movimientos.
  Al arrancar, Spring continúa la cola. Un cálculo interrumpido se revierte junto con su borrado de avisos.
- Resumen pendiente: se muestra la última fotografía disponible con su hora y aviso; el usuario puede volver a consultar.
- Resumen inexistente o migración todavía ausente: se calcula al consultar con las consultas anteriores.
  Si existe la migración, consultar un mes que falta deja solicitado ese mes y su anterior.
- Error de un mes: se registra en logs, sus avisos permanecen y otros meses pueden continuar.
- Importación con triggers deshabilitados: después de restaurarlos, ejecutar
  `SELECT reportes.solicitar_reconstruccion_dashboard();` y esperar a vaciar la cola.
- Vuelta al cálculo directo: configurar `DASHBOARD_RESUMEN_ENABLED=false` y reiniciar.
  También detiene el job; la cola permanece y se procesará al volver a habilitarlo.

Variables opcionales: `DASHBOARD_RESUMEN_REFRESH_DELAY_MS`, `DASHBOARD_RESUMEN_INITIAL_DELAY_MS`
y `DASHBOARD_RESUMEN_BATCH_SIZE`. El tamaño de lote se limita entre 1 y 120.
Mantener los intervalos positivos. Supervisar el aviso más antiguo de la cola y los errores del job:
una cola que no se vacía puede indicar fallos persistentes o un ritmo de movimientos superior al recálculo.

Para índices concurrentes interrumpidos, revisar `pg_index.indisvalid` antes de reintentarlos:
`IF NOT EXISTS` no reconstruye por sí solo un índice inválido.

Referencias técnicas: [programación de tareas en Spring](https://docs.spring.io/spring-framework/reference/integration/scheduling.html)
y [bloqueos advisory de PostgreSQL](https://www.postgresql.org/docs/current/explicit-locking.html#ADVISORY-LOCKS).
