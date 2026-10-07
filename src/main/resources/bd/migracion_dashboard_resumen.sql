-- PostgreSQL 18. Migración aditiva; ejecutar completa con ON_ERROR_STOP.
-- No calcula KPIs dentro de las transacciones del negocio: sólo deja avisos.
-- La carga inicial y los recálculos los ejecuta Spring después del COMMIT.
BEGIN;
SET LOCAL lock_timeout = '5s';
CREATE SCHEMA IF NOT EXISTS reportes;

CREATE TABLE IF NOT EXISTS reportes.dashboard_mensual (
    periodo date PRIMARY KEY CHECK (extract(day FROM periodo) = 1),
    ventas_brutas numeric(20,2) NOT NULL,
    devoluciones_ventas numeric(20,2) NOT NULL,
    compras_brutas numeric(20,2) NOT NULL,
    devoluciones_compras numeric(20,2) NOT NULL,
    ingresos numeric(20,2) NOT NULL,
    egresos numeric(20,2) NOT NULL,
    produccion_buena bigint NOT NULL,
    produccion_rechazada bigint NOT NULL,
    extraccion_m3 numeric(24,3) NOT NULL,
    ventas_confirmadas bigint NOT NULL,
    ventas_pendientes bigint NOT NULL,
    compras_recibidas bigint NOT NULL,
    compras_pendientes bigint NOT NULL,
    revision bigint NOT NULL DEFAULT 1,
    actualizado_en timestamptz NOT NULL
);

CREATE TABLE IF NOT EXISTS reportes.dashboard_financiero (
    id smallint PRIMARY KEY CHECK (id = 1),
    saldo_disponible numeric(20,2) NOT NULL,
    cuentas_cobrar numeric(20,2) NOT NULL,
    cuentas_cobrar_vencidas numeric(20,2) NOT NULL,
    cuentas_pagar numeric(20,2) NOT NULL,
    cuentas_pagar_vencidas numeric(20,2) NOT NULL,
    fecha_calculo date NOT NULL,
    revision bigint NOT NULL DEFAULT 1,
    actualizado_en timestamptz NOT NULL
);

-- Cada aviso tiene su propia identidad. No usar MAX(id) como cursor:
-- dos transacciones pueden confirmar en un orden distinto al de sus IDs.
-- periodo NULL representa la situación financiera actual.
CREATE TABLE IF NOT EXISTS reportes.dashboard_pendientes (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    periodo date CHECK (periodo IS NULL OR extract(day FROM periodo) = 1),
    solicitado_en timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX IF NOT EXISTS idx_dashboard_pendientes_periodo
    ON reportes.dashboard_pendientes (periodo, id);

CREATE OR REPLACE FUNCTION reportes.marcar_dashboard_mes(p_fecha date)
RETURNS void LANGUAGE sql AS $$
    INSERT INTO reportes.dashboard_pendientes(periodo)
    SELECT date_trunc('month', p_fecha)::date WHERE p_fecha IS NOT NULL;
$$;

CREATE OR REPLACE FUNCTION reportes.marcar_dashboard_financiero()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO reportes.dashboard_pendientes(periodo) VALUES (NULL);
    RETURN NULL;
END;
$$;

CREATE OR REPLACE FUNCTION reportes.marcar_dashboard_movimiento()
RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    fechas date[] := ARRAY[]::date[];
    fila jsonb;
    anterior jsonb := to_jsonb(OLD);
    nueva jsonb := to_jsonb(NEW);
    mes date;
BEGIN
    -- Un cambio de fecha afecta tanto al mes antiguo como al nuevo.
    FOR fila IN SELECT valor FROM unnest(ARRAY[anterior, nueva]) AS t(valor)
                WHERE valor IS NOT NULL LOOP
        IF TG_TABLE_NAME = 'produccion_detalle' THEN
            fechas := array_append(fechas, (SELECT fecha FROM produccion.registros_produccion
                                           WHERE id = (fila->>'registro_id')::bigint));
        ELSIF TG_TABLE_NAME = 'extraccion_detalle' THEN
            fechas := array_append(fechas, (SELECT fecha FROM extraccion.registros_extraccion
                                           WHERE id = (fila->>'registro_id')::bigint));
        ELSE
            fechas := array_append(fechas, (fila->>'fecha')::date);
        END IF;
    END LOOP;

    -- La inclusión de una devolución depende también del estado del padre.
    IF TG_TABLE_NAME = 'ventas' AND
       (TG_OP <> 'UPDATE' OR anterior->>'estado' IS DISTINCT FROM nueva->>'estado') THEN
        fechas := fechas || ARRAY(SELECT fecha FROM comercial.devoluciones_venta
                                 WHERE venta_id IN ((anterior->>'id')::bigint, (nueva->>'id')::bigint));
    ELSIF TG_TABLE_NAME = 'compras' AND
       (TG_OP <> 'UPDATE' OR anterior->>'estado' IS DISTINCT FROM nueva->>'estado') THEN
        fechas := fechas || ARRAY(SELECT fecha FROM comercial.devoluciones_compra
                                 WHERE compra_id IN ((anterior->>'id')::bigint, (nueva->>'id')::bigint));
    END IF;

    FOR mes IN SELECT DISTINCT date_trunc('month', fecha)::date
               FROM unnest(fechas) AS t(fecha) WHERE fecha IS NOT NULL ORDER BY 1 LOOP
        PERFORM reportes.marcar_dashboard_mes(mes);
    END LOOP;
    RETURN NULL;
END;
$$;

-- Conserva el criterio del dashboard anterior para datos históricos M3.
-- Si cambia el catálogo, invalida los meses de extracción que dependían de él.
CREATE OR REPLACE FUNCTION reportes.marcar_dashboard_unidad()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_TABLE_NAME = 'productos' THEN
        IF OLD.unidad_medida_id IS NOT DISTINCT FROM NEW.unidad_medida_id THEN RETURN NULL; END IF;
        INSERT INTO reportes.dashboard_pendientes(periodo)
        SELECT DISTINCT date_trunc('month', r.fecha)::date
        FROM extraccion.extraccion_detalle d JOIN extraccion.registros_extraccion r ON r.id=d.registro_id
        WHERE d.producto_id=NEW.id;
    ELSE
        IF OLD.codigo IS NOT DISTINCT FROM NEW.codigo THEN RETURN NULL; END IF;
        INSERT INTO reportes.dashboard_pendientes(periodo)
        SELECT DISTINCT date_trunc('month', r.fecha)::date
        FROM extraccion.extraccion_detalle d JOIN extraccion.registros_extraccion r ON r.id=d.registro_id
        JOIN inventario.productos p ON p.id=d.producto_id WHERE p.unidad_medida_id=NEW.id;
    END IF;
    RETURN NULL;
END;
$$;

-- Reutilizable para reconstruir después de una importación que deshabilitó triggers.
-- Incluye el mes anterior para las variaciones y meses con resumen que ahora están vacíos.
CREATE OR REPLACE FUNCTION reportes.solicitar_reconstruccion_dashboard()
RETURNS void LANGUAGE sql AS $$
    WITH origen AS (
        SELECT date_trunc('month', fecha)::date AS mes FROM comercial.ventas
        UNION SELECT date_trunc('month', fecha)::date FROM comercial.compras
        UNION SELECT date_trunc('month', fecha)::date FROM comercial.devoluciones_venta
        UNION SELECT date_trunc('month', fecha)::date FROM comercial.devoluciones_compra
        UNION SELECT date_trunc('month', fecha)::date FROM finanzas.movimientos_caja_bancos
        UNION SELECT date_trunc('month', fecha)::date FROM produccion.registros_produccion
        UNION SELECT date_trunc('month', fecha)::date FROM extraccion.registros_extraccion
        UNION SELECT date_trunc('month', current_timestamp AT TIME ZONE 'America/Lima')::date
    ), limites AS (
        SELECT least(min(mes)::timestamp-interval '1 month',
                     (SELECT min(periodo)::timestamp FROM reportes.dashboard_mensual)) AS desde,
               greatest(max(mes)::timestamp,
                        (SELECT max(periodo)::timestamp FROM reportes.dashboard_mensual)) AS hasta
        FROM origen
    )
    INSERT INTO reportes.dashboard_pendientes(periodo)
    SELECT serie.mes::date FROM limites CROSS JOIN LATERAL
      generate_series(limites.desde, limites.hasta, interval '1 month') AS serie(mes);
    INSERT INTO reportes.dashboard_pendientes(periodo) VALUES (NULL);
$$;

CREATE OR REPLACE FUNCTION reportes.marcar_dashboard_truncate()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    PERFORM reportes.solicitar_reconstruccion_dashboard();
    RETURN NULL;
END;
$$;

DO $$
DECLARE tabla text;
BEGIN
    FOREACH tabla IN ARRAY ARRAY['comercial.ventas', 'comercial.compras',
        'comercial.devoluciones_venta', 'comercial.devoluciones_compra',
        'finanzas.movimientos_caja_bancos', 'produccion.registros_produccion',
        'produccion.produccion_detalle', 'extraccion.registros_extraccion',
        'extraccion.extraccion_detalle'] LOOP
        EXECUTE format('CREATE OR REPLACE TRIGGER trg_dashboard_mes AFTER INSERT OR UPDATE OR DELETE ON %s
                       FOR EACH ROW EXECUTE FUNCTION reportes.marcar_dashboard_movimiento()', tabla);
        EXECUTE format('CREATE OR REPLACE TRIGGER trg_dashboard_truncate BEFORE TRUNCATE ON %s
                       FOR EACH STATEMENT EXECUTE FUNCTION reportes.marcar_dashboard_truncate()', tabla);
    END LOOP;
    FOREACH tabla IN ARRAY ARRAY['finanzas.cuentas_financieras',
        'finanzas.cuentas_por_cobrar', 'finanzas.cuentas_por_pagar'] LOOP
        EXECUTE format('CREATE OR REPLACE TRIGGER trg_dashboard_finanzas AFTER INSERT OR UPDATE OR DELETE OR TRUNCATE ON %s
                       FOR EACH STATEMENT EXECUTE FUNCTION reportes.marcar_dashboard_financiero()', tabla);
    END LOOP;
END;
$$;
CREATE OR REPLACE TRIGGER trg_dashboard_unidad AFTER UPDATE OF unidad_medida_id ON inventario.productos
FOR EACH ROW EXECUTE FUNCTION reportes.marcar_dashboard_unidad();
CREATE OR REPLACE TRIGGER trg_dashboard_codigo_unidad AFTER UPDATE OF codigo ON general.unidades_medida
FOR EACH ROW EXECUTE FUNCTION reportes.marcar_dashboard_unidad();

CREATE OR REPLACE FUNCTION reportes.actualizar_dashboard_mes(p_periodo date)
RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE avisos bigint[];
BEGIN
    IF p_periodo IS NULL OR extract(day FROM p_periodo) <> 1 THEN
        RAISE EXCEPTION 'El periodo debe ser el primer día del mes';
    END IF;
    -- Bloqueo de transacción: funciona también con pool de conexiones por transacción.
    IF NOT pg_try_advisory_xact_lock(714820, 1) THEN RETURN false; END IF;
    SELECT array_agg(id) INTO avisos FROM reportes.dashboard_pendientes WHERE periodo=p_periodo;
    IF avisos IS NULL AND EXISTS (SELECT 1 FROM reportes.dashboard_mensual WHERE periodo=p_periodo) THEN
        RETURN false;
    END IF;

    -- Una sola sentencia para leer todos los KPI con la misma fotografía de los datos.
    WITH ventas AS (
        SELECT coalesce(sum(total) FILTER (WHERE estado='confirmada'),0) AS bruto,
               count(*) FILTER (WHERE estado='confirmada') AS confirmadas,
               count(*) FILTER (WHERE estado='pendiente') AS pendientes
        FROM comercial.ventas WHERE fecha>=p_periodo AND fecha<p_periodo+interval '1 month'
    ), dv AS (
        SELECT coalesce(sum(d.monto_total),0) AS total FROM comercial.devoluciones_venta d
        JOIN comercial.ventas v ON v.id=d.venta_id WHERE d.estado='registrada' AND v.estado='confirmada'
        AND d.fecha>=p_periodo AND d.fecha<p_periodo+interval '1 month'
    ), compras AS (
        SELECT coalesce(sum(total) FILTER (WHERE estado='recibida'),0) AS bruto,
               count(*) FILTER (WHERE estado='recibida') AS recibidas,
               count(*) FILTER (WHERE estado='pendiente') AS pendientes
        FROM comercial.compras WHERE fecha>=p_periodo AND fecha<p_periodo+interval '1 month'
    ), dc AS (
        SELECT coalesce(sum(d.monto_total),0) AS total FROM comercial.devoluciones_compra d
        JOIN comercial.compras c ON c.id=d.compra_id WHERE d.estado='registrada' AND c.estado='recibida'
        AND d.fecha>=p_periodo AND d.fecha<p_periodo+interval '1 month'
    ), caja AS (
        SELECT coalesce(sum(monto) FILTER (WHERE tipo_movimiento='ingreso'),0) AS ingresos,
               coalesce(sum(monto) FILTER (WHERE tipo_movimiento='egreso'),0) AS egresos
        FROM finanzas.movimientos_caja_bancos WHERE origen_tabla IS DISTINCT FROM 'finanzas.transferencias'
        AND fecha>=p_periodo AND fecha<p_periodo+interval '1 month'
    ), produccion AS (
        SELECT coalesce(sum(d.cantidad_buena),0) AS buena, coalesce(sum(d.cantidad_rechazada),0) AS rechazada
        FROM produccion.produccion_detalle d JOIN produccion.registros_produccion r ON r.id=d.registro_id
        WHERE r.fecha>=p_periodo AND r.fecha<p_periodo+interval '1 month'
    ), extraccion AS (
        SELECT coalesce(sum(d.cantidad_extraida),0) AS volumen FROM extraccion.extraccion_detalle d
        JOIN extraccion.registros_extraccion r ON r.id=d.registro_id
        JOIN inventario.productos p ON p.id=d.producto_id
        JOIN general.unidades_medida u ON u.id=p.unidad_medida_id
        WHERE upper(u.codigo)='M3' AND r.fecha>=p_periodo AND r.fecha<p_periodo+interval '1 month'
    )
    INSERT INTO reportes.dashboard_mensual AS destino
        (periodo, ventas_brutas, devoluciones_ventas, compras_brutas, devoluciones_compras,
         ingresos, egresos, produccion_buena, produccion_rechazada, extraccion_m3,
         ventas_confirmadas, ventas_pendientes, compras_recibidas, compras_pendientes, actualizado_en)
    SELECT p_periodo, ventas.bruto, dv.total, compras.bruto, dc.total, caja.ingresos, caja.egresos,
           produccion.buena, produccion.rechazada, extraccion.volumen,
           ventas.confirmadas, ventas.pendientes, compras.recibidas, compras.pendientes, clock_timestamp()
    FROM ventas CROSS JOIN dv CROSS JOIN compras CROSS JOIN dc CROSS JOIN caja CROSS JOIN produccion CROSS JOIN extraccion
    WHERE true
    ON CONFLICT (periodo) DO UPDATE SET
        ventas_brutas=excluded.ventas_brutas, devoluciones_ventas=excluded.devoluciones_ventas,
        compras_brutas=excluded.compras_brutas, devoluciones_compras=excluded.devoluciones_compras,
        ingresos=excluded.ingresos, egresos=excluded.egresos, produccion_buena=excluded.produccion_buena,
        produccion_rechazada=excluded.produccion_rechazada, extraccion_m3=excluded.extraccion_m3,
        ventas_confirmadas=excluded.ventas_confirmadas, ventas_pendientes=excluded.ventas_pendientes,
        compras_recibidas=excluded.compras_recibidas, compras_pendientes=excluded.compras_pendientes,
        revision=destino.revision+1, actualizado_en=excluded.actualizado_en;

    -- Sólo los avisos capturados ANTES del cálculo. Nunca DELETE WHERE periodo=...
    DELETE FROM reportes.dashboard_pendientes WHERE id=ANY(avisos);
    RETURN true;
END;
$$;

CREATE OR REPLACE FUNCTION reportes.actualizar_dashboard_financiero()
RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE avisos bigint[];
        hoy date := (current_timestamp AT TIME ZONE 'America/Lima')::date;
BEGIN
    IF NOT pg_try_advisory_xact_lock(714820, 1) THEN RETURN false; END IF;
    SELECT array_agg(id) INTO avisos FROM reportes.dashboard_pendientes WHERE periodo IS NULL;
    IF avisos IS NULL AND EXISTS (SELECT 1 FROM reportes.dashboard_financiero WHERE id=1 AND fecha_calculo=hoy) THEN
        RETURN false;
    END IF;
    WITH saldos AS (
        SELECT coalesce(sum(saldo_actual),0) AS disponible FROM finanzas.cuentas_financieras
        WHERE activo=true AND moneda='PEN'
    ), cobrar AS (
        SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) AS pendiente,
               coalesce(sum(greatest(monto_total-monto_pagado,0)) FILTER (WHERE fecha_vencimiento<hoy),0) AS vencido
        FROM finanzas.cuentas_por_cobrar WHERE estado IN ('pendiente','parcial','vencido')
    ), pagar AS (
        SELECT coalesce(sum(greatest(monto_total-monto_pagado,0)),0) AS pendiente,
               coalesce(sum(greatest(monto_total-monto_pagado,0)) FILTER (WHERE fecha_vencimiento<hoy),0) AS vencido
        FROM finanzas.cuentas_por_pagar WHERE estado IN ('pendiente','parcial','vencido')
    )
    INSERT INTO reportes.dashboard_financiero AS destino
        (id, saldo_disponible, cuentas_cobrar, cuentas_cobrar_vencidas,
         cuentas_pagar, cuentas_pagar_vencidas, fecha_calculo, actualizado_en)
    SELECT 1, saldos.disponible, cobrar.pendiente, cobrar.vencido, pagar.pendiente, pagar.vencido, hoy, clock_timestamp()
    FROM saldos CROSS JOIN cobrar CROSS JOIN pagar
    WHERE true
    ON CONFLICT (id) DO UPDATE SET
        saldo_disponible=excluded.saldo_disponible, cuentas_cobrar=excluded.cuentas_cobrar,
        cuentas_cobrar_vencidas=excluded.cuentas_cobrar_vencidas, cuentas_pagar=excluded.cuentas_pagar,
        cuentas_pagar_vencidas=excluded.cuentas_pagar_vencidas, fecha_calculo=excluded.fecha_calculo,
        revision=destino.revision+1, actualizado_en=excluded.actualizado_en;
    DELETE FROM reportes.dashboard_pendientes WHERE id=ANY(avisos);
    RETURN true;
END;
$$;

SELECT reportes.solicitar_reconstruccion_dashboard();
COMMIT;
