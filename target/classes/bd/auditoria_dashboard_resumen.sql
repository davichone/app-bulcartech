-- Sólo lectura. Ejecutar después de terminar la carga inicial.
-- Compara los KPI base con las mismas reglas del DashboardCalculoService.
-- Con avisos pendientes, una diferencia puede ser una actualización aún no procesada.
BEGIN TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY;

-- Estado de la carga. Debe llegar a cero en un periodo sin escrituras.
SELECT coalesce(periodo::text, 'FINANZAS ACTUALES') AS resumen,
       count(*) AS avisos, min(solicitado_en) AS pendiente_desde
FROM reportes.dashboard_pendientes GROUP BY periodo ORDER BY periodo NULLS FIRST;

-- Evita interpretar una tabla todavía vacía como una comparación correcta.
WITH actual AS (SELECT date_trunc('month', current_timestamp AT TIME ZONE 'America/Lima')::date AS mes),
     requeridos AS (SELECT mes FROM actual UNION SELECT (mes-interval '1 month')::date FROM actual)
SELECT 'Falta resumen mensual: ' || mes::text AS problema FROM requeridos r
WHERE NOT EXISTS (SELECT 1 FROM reportes.dashboard_mensual m WHERE m.periodo=r.mes)
UNION ALL SELECT 'Falta resumen financiero' WHERE NOT EXISTS (SELECT 1 FROM reportes.dashboard_financiero WHERE id=1)
UNION ALL SELECT 'Resumen financiero de otro día' FROM reportes.dashboard_financiero
WHERE fecha_calculo<>(current_timestamp AT TIME ZONE 'America/Lima')::date;

-- Devuelve únicamente diferencias. Cero filas = coincidencia de los KPI mensuales almacenados.
SELECT m.periodo, k.campo, k.almacenado, k.calculado
FROM reportes.dashboard_mensual m
CROSS JOIN LATERAL (VALUES
    ('ventas_brutas', m.ventas_brutas,
     (SELECT coalesce(sum(total),0) FROM comercial.ventas WHERE estado='confirmada'
      AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('devoluciones_ventas', m.devoluciones_ventas,
     (SELECT coalesce(sum(d.monto_total),0) FROM comercial.devoluciones_venta d JOIN comercial.ventas v ON v.id=d.venta_id
      WHERE d.estado='registrada' AND v.estado='confirmada' AND d.fecha>=m.periodo AND d.fecha<m.periodo+interval '1 month')),
    ('compras_brutas', m.compras_brutas,
     (SELECT coalesce(sum(total),0) FROM comercial.compras WHERE estado='recibida'
      AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('devoluciones_compras', m.devoluciones_compras,
     (SELECT coalesce(sum(d.monto_total),0) FROM comercial.devoluciones_compra d JOIN comercial.compras c ON c.id=d.compra_id
      WHERE d.estado='registrada' AND c.estado='recibida' AND d.fecha>=m.periodo AND d.fecha<m.periodo+interval '1 month')),
    ('ingresos', m.ingresos,
     (SELECT coalesce(sum(monto),0) FROM finanzas.movimientos_caja_bancos WHERE tipo_movimiento='ingreso'
      AND origen_tabla IS DISTINCT FROM 'finanzas.transferencias' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('egresos', m.egresos,
     (SELECT coalesce(sum(monto),0) FROM finanzas.movimientos_caja_bancos WHERE tipo_movimiento='egreso'
      AND origen_tabla IS DISTINCT FROM 'finanzas.transferencias' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('produccion_buena', m.produccion_buena::numeric,
     (SELECT coalesce(sum(d.cantidad_buena),0) FROM produccion.produccion_detalle d
      JOIN produccion.registros_produccion r ON r.id=d.registro_id WHERE r.fecha>=m.periodo AND r.fecha<m.periodo+interval '1 month')),
    ('produccion_rechazada', m.produccion_rechazada::numeric,
     (SELECT coalesce(sum(d.cantidad_rechazada),0) FROM produccion.produccion_detalle d
      JOIN produccion.registros_produccion r ON r.id=d.registro_id WHERE r.fecha>=m.periodo AND r.fecha<m.periodo+interval '1 month')),
    ('extraccion_m3', m.extraccion_m3,
     (SELECT coalesce(sum(d.cantidad_extraida),0) FROM extraccion.extraccion_detalle d
      JOIN extraccion.registros_extraccion r ON r.id=d.registro_id JOIN inventario.productos p ON p.id=d.producto_id
      JOIN general.unidades_medida u ON u.id=p.unidad_medida_id
      WHERE upper(u.codigo)='M3' AND r.fecha>=m.periodo AND r.fecha<m.periodo+interval '1 month')),
    ('ventas_confirmadas', m.ventas_confirmadas::numeric,
     (SELECT count(*) FROM comercial.ventas WHERE estado='confirmada' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('ventas_pendientes', m.ventas_pendientes::numeric,
     (SELECT count(*) FROM comercial.ventas WHERE estado='pendiente' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('compras_recibidas', m.compras_recibidas::numeric,
     (SELECT count(*) FROM comercial.compras WHERE estado='recibida' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month')),
    ('compras_pendientes', m.compras_pendientes::numeric,
     (SELECT count(*) FROM comercial.compras WHERE estado='pendiente' AND fecha>=m.periodo AND fecha<m.periodo+interval '1 month'))
) AS k(campo, almacenado, calculado)
WHERE k.almacenado IS DISTINCT FROM k.calculado ORDER BY m.periodo, k.campo;

-- Devuelve únicamente diferencias financieras; la fecha es siempre la de Lima.
WITH hoy AS (SELECT (current_timestamp AT TIME ZONE 'America/Lima')::date AS fecha)
SELECT k.campo, k.almacenado, k.calculado
FROM reportes.dashboard_financiero f CROSS JOIN hoy
CROSS JOIN LATERAL (VALUES
    ('saldo_disponible', f.saldo_disponible,
     (SELECT coalesce(sum(saldo_actual),0) FROM finanzas.cuentas_financieras WHERE activo=true AND moneda='PEN')),
    ('cuentas_cobrar', f.cuentas_cobrar,
     (SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) FROM finanzas.cuentas_por_cobrar WHERE estado IN ('pendiente','parcial','vencido'))),
    ('cuentas_cobrar_vencidas', f.cuentas_cobrar_vencidas,
     (SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) FROM finanzas.cuentas_por_cobrar
      WHERE estado IN ('pendiente','parcial','vencido') AND fecha_vencimiento<hoy.fecha)),
    ('cuentas_pagar', f.cuentas_pagar,
     (SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) FROM finanzas.cuentas_por_pagar WHERE estado IN ('pendiente','parcial','vencido'))),
    ('cuentas_pagar_vencidas', f.cuentas_pagar_vencidas,
     (SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) FROM finanzas.cuentas_por_pagar
      WHERE estado IN ('pendiente','parcial','vencido') AND fecha_vencimiento<hoy.fecha))
) AS k(campo, almacenado, calculado)
WHERE f.id=1 AND k.almacenado IS DISTINCT FROM k.calculado;

-- Debe existir una fila financiera y los dos meses consultados.
SELECT id, fecha_calculo, actualizado_en FROM reportes.dashboard_financiero;
SELECT periodo, actualizado_en FROM reportes.dashboard_mensual ORDER BY periodo;

-- Revisión del supuesto M3: cualquier fila requiere corregir el catálogo/dato histórico.
SELECT d.id AS detalle_id, d.producto_id, u.codigo AS unidad
FROM extraccion.extraccion_detalle d JOIN inventario.productos p ON p.id=d.producto_id
JOIN general.unidades_medida u ON u.id=p.unidad_medida_id WHERE upper(u.codigo)<>'M3';

-- Revisión de monedas: el criterio heredado del saldo disponible suma únicamente PEN.
SELECT moneda, count(*) AS cuentas FROM finanzas.cuentas_financieras WHERE moneda<>'PEN' GROUP BY moneda;
SELECT moneda, count(*) AS ventas FROM comercial.ventas WHERE moneda<>'PEN' GROUP BY moneda;
COMMIT;
