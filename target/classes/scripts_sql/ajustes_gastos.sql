BEGIN;

-- Código interno y usuario real que registra la operación.
ALTER TABLE finanzas.gastos
    ADD COLUMN IF NOT EXISTS codigo character varying(30),
    ADD COLUMN IF NOT EXISTS usuario_id bigint;

-- Conserva los gastos históricos y les asigna un código estable.
UPDATE finanzas.gastos
SET codigo = 'GTO-' || lpad(id::text, 8, '0')
WHERE codigo IS NULL;

ALTER TABLE finanzas.gastos
    ALTER COLUMN codigo SET NOT NULL,
    ALTER COLUMN registrado_por_id DROP NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'gastos_usuario_id_fkey'
          AND conrelid = 'finanzas.gastos'::regclass
    ) THEN
        ALTER TABLE finanzas.gastos
            ADD CONSTRAINT gastos_usuario_id_fkey
            FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS gastos_codigo_uk
    ON finanzas.gastos(codigo);

-- Evita registrar dos veces el mismo comprobante del mismo proveedor.
CREATE UNIQUE INDEX IF NOT EXISTS gastos_documento_proveedor_uk
    ON finanzas.gastos(
        COALESCE(proveedor_id, 0),
        COALESCE(tipo_documento, ''),
        numero_documento
    )
    WHERE numero_documento IS NOT NULL;

-- El estado del gasto representa su ciclo operativo, no si la deuda fue pagada.
UPDATE finanzas.gastos SET estado = 'confirmado' WHERE estado = 'pagado';
ALTER TABLE finanzas.gastos DROP CONSTRAINT IF EXISTS gastos_estado_check;
ALTER TABLE finanzas.gastos
    ADD CONSTRAINT gastos_estado_check
    CHECK (estado IN ('pendiente', 'confirmado', 'anulado'));

-- Un gasto a crédito solo puede originar una cuenta por pagar.
CREATE UNIQUE INDEX IF NOT EXISTS cuentas_por_pagar_gasto_uk
    ON finanzas.cuentas_por_pagar(gasto_id)
    WHERE gasto_id IS NOT NULL;

COMMIT;
