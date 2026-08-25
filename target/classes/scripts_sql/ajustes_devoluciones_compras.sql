BEGIN;

CREATE TABLE IF NOT EXISTS comercial.devoluciones_compra (
    id bigserial PRIMARY KEY,
    codigo varchar(30) NOT NULL UNIQUE,
    compra_id bigint NOT NULL REFERENCES comercial.compras(id),
    almacen_id bigint NOT NULL REFERENCES general.almacenes(id),
    cuenta_financiera_id bigint REFERENCES finanzas.cuentas_financieras(id),
    usuario_id bigint REFERENCES seguridad.usuarios(id),
    fecha date NOT NULL DEFAULT CURRENT_DATE,
    motivo varchar(200) NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_aplicado_cxp numeric(12,2) NOT NULL DEFAULT 0,
    monto_reintegrado numeric(12,2) NOT NULL DEFAULT 0,
    estado varchar(20) NOT NULL DEFAULT 'registrada',
    observaciones text,
    created_at timestamp without time zone NOT NULL DEFAULT now(),
    CONSTRAINT devoluciones_compra_monto_check CHECK (monto_total > 0),
    CONSTRAINT devoluciones_compra_distribucion_check CHECK (
        monto_aplicado_cxp >= 0 AND monto_reintegrado >= 0
        AND monto_aplicado_cxp + monto_reintegrado = monto_total),
    CONSTRAINT devoluciones_compra_estado_check CHECK (estado IN ('registrada'))
);

CREATE TABLE IF NOT EXISTS comercial.devolucion_compra_detalle (
    id bigserial PRIMARY KEY,
    devolucion_compra_id bigint NOT NULL REFERENCES comercial.devoluciones_compra(id),
    compra_detalle_id bigint NOT NULL REFERENCES comercial.compra_detalle(id),
    producto_id bigint NOT NULL REFERENCES inventario.productos(id),
    cantidad numeric(14,3) NOT NULL CHECK (cantidad > 0),
    costo_unitario numeric(10,4) NOT NULL CHECK (costo_unitario >= 0),
    subtotal numeric(12,2) NOT NULL CHECK (subtotal >= 0),
    UNIQUE (devolucion_compra_id, compra_detalle_id)
);

CREATE INDEX IF NOT EXISTS devoluciones_compra_compra_fecha_idx
    ON comercial.devoluciones_compra(compra_id, fecha DESC, id DESC);
CREATE INDEX IF NOT EXISTS devolucion_compra_detalle_original_idx
    ON comercial.devolucion_compra_detalle(compra_detalle_id);

INSERT INTO inventario.tipos_movimiento_inventario(codigo, nombre, naturaleza)
VALUES ('DEVOLUCION_COMPRA_SALIDA', 'Salida por devolución de compra', 'salida')
ON CONFLICT (codigo) DO NOTHING;

COMMIT;
