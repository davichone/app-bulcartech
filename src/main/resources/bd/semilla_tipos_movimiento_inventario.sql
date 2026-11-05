-- Catálogo requerido por StockMovementService. Seguro para ejecutar más de una vez.
INSERT INTO inventario.tipos_movimiento_inventario (codigo, nombre, naturaleza)
VALUES
    ('PRODUCCION_CONSUMO', 'Consumo de producción', 'salida'),
    ('PRODUCCION_ENTRADA', 'Ingreso de producción', 'entrada'),
    ('COMPRA_ENTRADA', 'Ingreso por compra', 'entrada'),
    ('VENTA_SALIDA', 'Salida por venta', 'salida'),
    ('DEVOLUCION_VENTA_ENTRADA', 'Ingreso por devolución de venta', 'entrada'),
    ('DEVOLUCION_COMPRA_SALIDA', 'Salida por devolución de compra', 'salida'),
    ('TRANSFERENCIA_SALIDA', 'Salida por transferencia', 'salida'),
    ('TRANSFERENCIA_ENTRADA', 'Ingreso por transferencia', 'entrada'),
    ('AJUSTE_ENTRADA', 'Ajuste de inventario de entrada', 'entrada'),
    ('AJUSTE_SALIDA', 'Ajuste de inventario de salida', 'salida'),
    ('EXTRACCION_ENTRADA', 'Ingreso por extracción', 'entrada')
ON CONFLICT (codigo) DO UPDATE
SET nombre = EXCLUDED.nombre,
    naturaleza = EXCLUDED.naturaleza;
