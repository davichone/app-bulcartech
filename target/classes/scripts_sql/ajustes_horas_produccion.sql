BEGIN;

ALTER TABLE produccion.registros_produccion
    ADD COLUMN IF NOT EXISTS horas numeric(6,2) NOT NULL DEFAULT 0;

ALTER TABLE produccion.registros_produccion
    DROP CONSTRAINT IF EXISTS registros_produccion_horas_check;
ALTER TABLE produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_horas_check CHECK (horas >= 0);

COMMENT ON COLUMN produccion.registros_produccion.horas
    IS 'Horas de trabajo empleadas en el registro de producción';

COMMIT;
