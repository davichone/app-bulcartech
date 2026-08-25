BEGIN;

CREATE TABLE IF NOT EXISTS comercial.devoluciones_venta (
    id bigserial PRIMARY KEY,
    codigo character varying(30) NOT NULL,
    venta_id bigint NOT NULL REFERENCES comercial.ventas(id),
    almacen_id bigint NOT NULL REFERENCES general.almacenes(id),
    cuenta_financiera_id bigint REFERENCES finanzas.cuentas_financieras(id),
    usuario_id bigint REFERENCES seguridad.usuarios(id),
    fecha date NOT NULL DEFAULT CURRENT_DATE,
    motivo character varying(200) NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_aplicado_cxc numeric(12,2) NOT NULL DEFAULT 0,
    monto_reembolsado numeric(12,2) NOT NULL DEFAULT 0,
    estado character varying(20) NOT NULL DEFAULT 'registrada',
    observaciones text,
    created_at timestamp without time zone NOT NULL DEFAULT now(),
    CONSTRAINT devoluciones_venta_monto_check CHECK (monto_total > 0),
    CONSTRAINT devoluciones_venta_aplicado_check CHECK (monto_aplicado_cxc >= 0),
    CONSTRAINT devoluciones_venta_reembolso_check CHECK (monto_reembolsado >= 0),
    CONSTRAINT devoluciones_venta_distribucion_check
        CHECK (monto_aplicado_cxc + monto_reembolsado = monto_total),
    CONSTRAINT devoluciones_venta_estado_check CHECK (estado IN ('registrada'))
);

CREATE TABLE IF NOT EXISTS comercial.devolucion_venta_detalle (
    id bigserial PRIMARY KEY,
    devolucion_venta_id bigint NOT NULL
        REFERENCES comercial.devoluciones_venta(id),
    venta_detalle_id bigint NOT NULL
        REFERENCES comercial.venta_detalle(id),
    producto_id bigint NOT NULL REFERENCES inventario.productos(id),
    cantidad numeric(12,3) NOT NULL,
    precio_unitario numeric(10,2) NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    CONSTRAINT devolucion_venta_detalle_cantidad_check CHECK (cantidad > 0),
    CONSTRAINT devolucion_venta_detalle_precio_check CHECK (precio_unitario >= 0),
    CONSTRAINT devolucion_venta_detalle_subtotal_check CHECK (subtotal >= 0),
    CONSTRAINT devolucion_venta_detalle_linea_uk
        UNIQUE (devolucion_venta_id, venta_detalle_id)
);

CREATE UNIQUE INDEX IF NOT EXISTS devoluciones_venta_codigo_uk
    ON comercial.devoluciones_venta(codigo);

CREATE INDEX IF NOT EXISTS devoluciones_venta_venta_fecha_idx
    ON comercial.devoluciones_venta(venta_id, fecha DESC, id DESC);

CREATE INDEX IF NOT EXISTS devolucion_venta_detalle_venta_detalle_idx
    ON comercial.devolucion_venta_detalle(venta_detalle_id);

INSERT INTO inventario.tipos_movimiento_inventario(codigo, nombre, naturaleza)
VALUES ('DEVOLUCION_VENTA_ENTRADA', 'Entrada por devolución de venta', 'entrada')
ON CONFLICT (codigo) DO NOTHING;

COMMIT;
