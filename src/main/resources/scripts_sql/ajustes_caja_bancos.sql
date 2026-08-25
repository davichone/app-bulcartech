BEGIN;

-- Permite auditar exactamente cómo cambió el saldo con cada movimiento.
-- Se mantienen nullable porque pueden existir movimientos históricos sin esta información.
ALTER TABLE finanzas.movimientos_caja_bancos
    ADD COLUMN IF NOT EXISTS saldo_anterior numeric(12,2),
    ADD COLUMN IF NOT EXISTS saldo_posterior numeric(12,2),
    ADD COLUMN IF NOT EXISTS observaciones text,
    ADD COLUMN IF NOT EXISTS operacion_uuid uuid,
    ADD COLUMN IF NOT EXISTS movimiento_reversion_id bigint;

-- Una reversión siempre debe apuntar a otro movimiento financiero.
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'movimientos_caja_bancos_reversion_fk'
          AND conrelid = 'finanzas.movimientos_caja_bancos'::regclass
    ) THEN
        ALTER TABLE finanzas.movimientos_caja_bancos
            ADD CONSTRAINT movimientos_caja_bancos_reversion_fk
            FOREIGN KEY (movimiento_reversion_id)
            REFERENCES finanzas.movimientos_caja_bancos(id);
    END IF;
END $$;

-- Impide revertir el mismo movimiento más de una vez.
CREATE UNIQUE INDEX IF NOT EXISTS movimientos_caja_bancos_reversion_uk
    ON finanzas.movimientos_caja_bancos(movimiento_reversion_id)
    WHERE movimiento_reversion_id IS NOT NULL;

-- Índices para el historial y sus filtros principales.
CREATE INDEX IF NOT EXISTS movimientos_caja_bancos_cuenta_fecha_idx
    ON finanzas.movimientos_caja_bancos(cuenta_financiera_id, fecha DESC, id DESC);

CREATE INDEX IF NOT EXISTS movimientos_caja_bancos_almacen_fecha_idx
    ON finanzas.movimientos_caja_bancos(almacen_id, fecha DESC, id DESC);

CREATE INDEX IF NOT EXISTS movimientos_caja_bancos_operacion_uuid_idx
    ON finanzas.movimientos_caja_bancos(operacion_uuid)
    WHERE operacion_uuid IS NOT NULL;

COMMIT;
