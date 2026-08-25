BEGIN;

-- Identificación, comprobante y auditoría de la venta.
ALTER TABLE comercial.ventas
    ADD COLUMN IF NOT EXISTS codigo character varying(30),
    ADD COLUMN IF NOT EXISTS tipo_documento character varying(20),
    ADD COLUMN IF NOT EXISTS serie_documento character varying(10),
    ADD COLUMN IF NOT EXISTS numero_documento character varying(20),
    ADD COLUMN IF NOT EXISTS usuario_id bigint;

-- Genera un código estable para ventas históricas antes de hacerlo obligatorio.
UPDATE comercial.ventas
SET codigo = 'VTA-' || lpad(id::text, 8, '0')
WHERE codigo IS NULL;

ALTER TABLE comercial.ventas
    ALTER COLUMN codigo SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'ventas_usuario_id_fkey'
          AND conrelid = 'comercial.ventas'::regclass
    ) THEN
        ALTER TABLE comercial.ventas
            ADD CONSTRAINT ventas_usuario_id_fkey
            FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ventas_codigo_uk
    ON comercial.ventas(codigo);

CREATE UNIQUE INDEX IF NOT EXISTS ventas_documento_uk
    ON comercial.ventas(tipo_documento, serie_documento, numero_documento)
    WHERE numero_documento IS NOT NULL;

-- Una venta de productos no necesita una máquina asociada.
ALTER TABLE comercial.venta_detalle
    ALTER COLUMN maquinaria_id DROP NOT NULL;

-- La confirmación comercial se separa del estado de cobro.
UPDATE comercial.ventas SET estado = 'confirmada' WHERE estado = 'pagada';
ALTER TABLE comercial.ventas DROP CONSTRAINT IF EXISTS ventas_estado_check;
ALTER TABLE comercial.ventas
    ADD CONSTRAINT ventas_estado_check
    CHECK (estado IN ('pendiente', 'confirmada', 'anulada'));

-- Yape, BCP, caja y bancos son cuentas financieras, no formas de pago.
UPDATE comercial.ventas SET forma_pago = 'contado' WHERE forma_pago IN ('yape', 'bcp');
ALTER TABLE comercial.ventas DROP CONSTRAINT IF EXISTS ventas_forma_pago_check;
ALTER TABLE comercial.ventas
    ADD CONSTRAINT ventas_forma_pago_check
    CHECK (forma_pago IN ('contado', 'credito'));

-- Cada venta a crédito solo puede originar una cuenta por cobrar.
CREATE UNIQUE INDEX IF NOT EXISTS cuentas_por_cobrar_venta_uk
    ON finanzas.cuentas_por_cobrar(venta_id);

-- Tipo de Kardex utilizado al confirmar una venta.
INSERT INTO inventario.tipos_movimiento_inventario(codigo, nombre, naturaleza)
VALUES ('VENTA_SALIDA', 'Salida por venta', 'salida')
ON CONFLICT (codigo) DO NOTHING;

COMMIT;
