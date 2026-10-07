-- Ejecutar separado de la migración, con autocommit y ON_ERROR_STOP.
-- CREATE INDEX CONCURRENTLY no puede ejecutarse dentro de BEGIN/COMMIT.
-- Ayudan al recálculo mensual; no cambian los datos ni las reglas de negocio.
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_ventas_fecha ON comercial.ventas(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_compras_fecha ON comercial.compras(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_devoluciones_venta_fecha ON comercial.devoluciones_venta(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_devoluciones_compra_fecha ON comercial.devoluciones_compra(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_caja_fecha ON finanzas.movimientos_caja_bancos(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_produccion_fecha ON produccion.registros_produccion(fecha);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_produccion_detalle_registro ON produccion.produccion_detalle(registro_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_dashboard_extraccion_fecha ON extraccion.registros_extraccion(fecha);
