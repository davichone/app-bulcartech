



\restrict ieokVgB4FpXNOW2clQJGMeKk1SPL18GIg0Ntf3OjnBHiYtNcec4ww6nin7jliNY






SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;






CREATE SCHEMA comercial;


ALTER SCHEMA comercial OWNER TO neondb_owner;






CREATE SCHEMA extraccion;


ALTER SCHEMA extraccion OWNER TO neondb_owner;






CREATE SCHEMA finanzas;


ALTER SCHEMA finanzas OWNER TO neondb_owner;






CREATE SCHEMA general;


ALTER SCHEMA general OWNER TO neondb_owner;






CREATE SCHEMA inventario;


ALTER SCHEMA inventario OWNER TO neondb_owner;






CREATE SCHEMA maquinaria;


ALTER SCHEMA maquinaria OWNER TO neondb_owner;






CREATE SCHEMA produccion;


ALTER SCHEMA produccion OWNER TO neondb_owner;






CREATE SCHEMA rrhh;


ALTER SCHEMA rrhh OWNER TO neondb_owner;






CREATE SCHEMA seguridad;


ALTER SCHEMA seguridad OWNER TO neondb_owner;






CREATE SCHEMA terceros;


ALTER SCHEMA terceros OWNER TO neondb_owner;

SET default_tablespace = '';

SET default_table_access_method = heap;






CREATE TABLE comercial.compra_detalle (
    id bigint NOT NULL,
    compra_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    costo_unitario numeric(10,4) NOT NULL,
    subtotal numeric(12,2) NOT NULL
);


ALTER TABLE comercial.compra_detalle OWNER TO neondb_owner;






CREATE SEQUENCE comercial.compra_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compra_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.compra_detalle_id_seq OWNED BY comercial.compra_detalle.id;







CREATE TABLE comercial.compras (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    proveedor_id bigint NOT NULL,
    almacen_destino_id bigint NOT NULL,
    comprador_id bigint NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    tipo_documento character varying(20),
    serie_documento character varying(10),
    numero_documento character varying(20),
    forma_pago character varying(20) NOT NULL,
    subtotal numeric(12,2) DEFAULT 0 NOT NULL,
    igv numeric(12,2) DEFAULT 0 NOT NULL,
    total numeric(12,2) DEFAULT 0 NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    usuario_id bigint,
    observaciones text,
    CONSTRAINT compras_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('recibida'::character varying)::text, ('anulada'::character varying)::text]))),
    CONSTRAINT compras_forma_pago_check CHECK (((forma_pago)::text = ANY (ARRAY[('contado'::character varying)::text, ('credito'::character varying)::text])))
);


ALTER TABLE comercial.compras OWNER TO neondb_owner;






CREATE SEQUENCE comercial.compras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compras_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.compras_id_seq OWNED BY comercial.compras.id;







CREATE TABLE comercial.devolucion_compra_detalle (
    id bigint NOT NULL,
    devolucion_compra_id bigint NOT NULL,
    compra_detalle_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    costo_unitario numeric(10,4) NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    CONSTRAINT devolucion_compra_detalle_cantidad_check CHECK ((cantidad > (0)::numeric)),
    CONSTRAINT devolucion_compra_detalle_costo_unitario_check CHECK ((costo_unitario >= (0)::numeric)),
    CONSTRAINT devolucion_compra_detalle_subtotal_check CHECK ((subtotal >= (0)::numeric))
);


ALTER TABLE comercial.devolucion_compra_detalle OWNER TO neondb_owner;






CREATE SEQUENCE comercial.devolucion_compra_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devolucion_compra_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.devolucion_compra_detalle_id_seq OWNED BY comercial.devolucion_compra_detalle.id;







CREATE TABLE comercial.devolucion_venta_detalle (
    id bigint NOT NULL,
    devolucion_venta_id bigint NOT NULL,
    venta_detalle_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(12,3) NOT NULL,
    precio_unitario numeric(10,2) NOT NULL,
    subtotal numeric(12,2) NOT NULL,
    CONSTRAINT devolucion_venta_detalle_cantidad_check CHECK ((cantidad > (0)::numeric)),
    CONSTRAINT devolucion_venta_detalle_precio_check CHECK ((precio_unitario >= (0)::numeric)),
    CONSTRAINT devolucion_venta_detalle_subtotal_check CHECK ((subtotal >= (0)::numeric))
);


ALTER TABLE comercial.devolucion_venta_detalle OWNER TO neondb_owner;






CREATE SEQUENCE comercial.devolucion_venta_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devolucion_venta_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.devolucion_venta_detalle_id_seq OWNED BY comercial.devolucion_venta_detalle.id;







CREATE TABLE comercial.devoluciones_compra (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    compra_id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    cuenta_financiera_id bigint,
    usuario_id bigint,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    motivo character varying(200) NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_aplicado_cxp numeric(12,2) DEFAULT 0 NOT NULL,
    monto_reintegrado numeric(12,2) DEFAULT 0 NOT NULL,
    estado character varying(20) DEFAULT 'registrada'::character varying NOT NULL,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT devoluciones_compra_distribucion_check CHECK (((monto_aplicado_cxp >= (0)::numeric) AND (monto_reintegrado >= (0)::numeric) AND ((monto_aplicado_cxp + monto_reintegrado) = monto_total))),
    CONSTRAINT devoluciones_compra_estado_check CHECK (((estado)::text = 'registrada'::text)),
    CONSTRAINT devoluciones_compra_monto_check CHECK ((monto_total > (0)::numeric))
);


ALTER TABLE comercial.devoluciones_compra OWNER TO neondb_owner;






CREATE SEQUENCE comercial.devoluciones_compra_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devoluciones_compra_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.devoluciones_compra_id_seq OWNED BY comercial.devoluciones_compra.id;







CREATE TABLE comercial.devoluciones_venta (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    venta_id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    cuenta_financiera_id bigint,
    usuario_id bigint,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    motivo character varying(200) NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_aplicado_cxc numeric(12,2) DEFAULT 0 NOT NULL,
    monto_reembolsado numeric(12,2) DEFAULT 0 NOT NULL,
    estado character varying(20) DEFAULT 'registrada'::character varying NOT NULL,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT devoluciones_venta_aplicado_check CHECK ((monto_aplicado_cxc >= (0)::numeric)),
    CONSTRAINT devoluciones_venta_distribucion_check CHECK (((monto_aplicado_cxc + monto_reembolsado) = monto_total)),
    CONSTRAINT devoluciones_venta_estado_check CHECK (((estado)::text = 'registrada'::text)),
    CONSTRAINT devoluciones_venta_monto_check CHECK ((monto_total > (0)::numeric)),
    CONSTRAINT devoluciones_venta_reembolso_check CHECK ((monto_reembolsado >= (0)::numeric))
);


ALTER TABLE comercial.devoluciones_venta OWNER TO neondb_owner;






CREATE SEQUENCE comercial.devoluciones_venta_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devoluciones_venta_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.devoluciones_venta_id_seq OWNED BY comercial.devoluciones_venta.id;







CREATE TABLE comercial.venta_detalle (
    id bigint NOT NULL,
    venta_id bigint NOT NULL,
    producto_id bigint,
    maquinaria_id bigint,
    alquiler_detalle_id bigint,
    descripcion character varying(200),
    cantidad numeric(12,3),
    precio_unitario numeric(10,2),
    subtotal numeric(12,2)
);


ALTER TABLE comercial.venta_detalle OWNER TO neondb_owner;






CREATE SEQUENCE comercial.venta_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.venta_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.venta_detalle_id_seq OWNED BY comercial.venta_detalle.id;







CREATE TABLE comercial.ventas (
    id bigint NOT NULL,
    cliente_id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    tipo_venta character varying(20) NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    forma_pago character varying(20) NOT NULL,
    moneda character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    subtotal numeric(12,2) DEFAULT 0 NOT NULL,
    igv numeric(12,2) DEFAULT 0 NOT NULL,
    total numeric(12,2) DEFAULT 0 NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    vendedor_id bigint,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    codigo character varying(30) NOT NULL,
    tipo_documento character varying(20),
    serie_documento character varying(10),
    numero_documento character varying(20),
    usuario_id bigint,
    CONSTRAINT ventas_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('confirmada'::character varying)::text, ('anulada'::character varying)::text]))),
    CONSTRAINT ventas_forma_pago_check CHECK (((forma_pago)::text = ANY (ARRAY[('contado'::character varying)::text, ('credito'::character varying)::text]))),
    CONSTRAINT ventas_tipo_venta_check CHECK (((tipo_venta)::text = ANY (ARRAY[('bloques'::character varying)::text, ('agregados'::character varying)::text, ('alquiler_maquinaria'::character varying)::text, ('mixto'::character varying)::text])))
);


ALTER TABLE comercial.ventas OWNER TO neondb_owner;






CREATE SEQUENCE comercial.ventas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.ventas_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE comercial.ventas_id_seq OWNED BY comercial.ventas.id;







CREATE TABLE extraccion.extraccion_detalle (
    id bigint NOT NULL,
    registro_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad_extraida numeric(14,3) NOT NULL,
    CONSTRAINT extraccion_detalle_cantidad_extraida_check CHECK ((cantidad_extraida > (0)::numeric))
);


ALTER TABLE extraccion.extraccion_detalle OWNER TO neondb_owner;






ALTER TABLE extraccion.extraccion_detalle ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME extraccion.extraccion_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);







CREATE TABLE extraccion.registros_extraccion (
    id bigint NOT NULL,
    cantera_id bigint NOT NULL,
    almacen_destino_id bigint NOT NULL,
    operador_id bigint,
    maquina_id bigint,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    usuario_id bigint
);


ALTER TABLE extraccion.registros_extraccion OWNER TO neondb_owner;






CREATE SEQUENCE extraccion.registros_extraccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNED BY extraccion.registros_extraccion.id;







CREATE TABLE finanzas.categorias_gasto (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    tipo character varying(30),
    CONSTRAINT categorias_gasto_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('produccion'::character varying)::text, ('extraccion'::character varying)::text, ('administrativo'::character varying)::text, ('maquinaria'::character varying)::text, ('otro'::character varying)::text])))
);


ALTER TABLE finanzas.categorias_gasto OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.categorias_gasto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNED BY finanzas.categorias_gasto.id;







CREATE TABLE finanzas.cuentas_financieras (
    id bigint NOT NULL,
    tipo character varying(10) NOT NULL,
    nombre character varying(100) NOT NULL,
    almacen_id bigint,
    banco character varying(50),
    numero_cuenta character varying(30),
    moneda character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    saldo_actual numeric(12,2) DEFAULT 0 NOT NULL,
    activo boolean DEFAULT true NOT NULL,
    CONSTRAINT cuentas_financieras_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('banco'::character varying)::text, ('caja'::character varying)::text])))
);


ALTER TABLE finanzas.cuentas_financieras OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.cuentas_financieras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNED BY finanzas.cuentas_financieras.id;







CREATE TABLE finanzas.cuentas_por_cobrar (
    id bigint NOT NULL,
    venta_id bigint NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_pagado numeric(12,2) DEFAULT 0 NOT NULL,
    fecha_vencimiento date,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT cuentas_por_cobrar_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('parcial'::character varying)::text, ('pagado'::character varying)::text, ('vencido'::character varying)::text])))
);


ALTER TABLE finanzas.cuentas_por_cobrar OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.cuentas_por_cobrar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNED BY finanzas.cuentas_por_cobrar.id;







CREATE TABLE finanzas.cuentas_por_pagar (
    id bigint NOT NULL,
    compra_id bigint,
    gasto_id bigint,
    proveedor_id bigint NOT NULL,
    monto_total numeric(12,2) NOT NULL,
    monto_pagado numeric(12,2) DEFAULT 0 NOT NULL,
    fecha_vencimiento date,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT cuentas_por_pagar_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('parcial'::character varying)::text, ('pagado'::character varying)::text, ('vencido'::character varying)::text])))
);


ALTER TABLE finanzas.cuentas_por_pagar OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.cuentas_por_pagar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNED BY finanzas.cuentas_por_pagar.id;







CREATE TABLE finanzas.gasto_detalle (
    id bigint NOT NULL,
    gasto_id bigint NOT NULL,
    descripcion character varying(200),
    cantidad numeric(10,2) DEFAULT 1,
    monto numeric(12,2) NOT NULL
);


ALTER TABLE finanzas.gasto_detalle OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.gasto_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNED BY finanzas.gasto_detalle.id;







CREATE TABLE finanzas.gastos (
    id bigint NOT NULL,
    categoria_gasto_id bigint NOT NULL,
    registrado_por_id bigint,
    proveedor_id bigint,
    almacen_id bigint NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    tipo_documento character varying(20),
    numero_documento character varying(20),
    monto_total numeric(12,2) NOT NULL,
    forma_pago character varying(20) NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    codigo character varying(30) NOT NULL,
    usuario_id bigint,
    CONSTRAINT gastos_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('confirmado'::character varying)::text, ('anulado'::character varying)::text]))),
    CONSTRAINT gastos_forma_pago_check CHECK (((forma_pago)::text = ANY (ARRAY[('contado'::character varying)::text, ('credito'::character varying)::text])))
);


ALTER TABLE finanzas.gastos OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.gastos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gastos_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.gastos_id_seq OWNED BY finanzas.gastos.id;







CREATE TABLE finanzas.movimientos_caja_bancos (
    id bigint NOT NULL,
    cuenta_financiera_id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    tipo_movimiento character varying(10) NOT NULL,
    concepto character varying(200),
    monto numeric(12,2) NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    origen_tabla character varying(50),
    origen_id bigint,
    registrado_por_id bigint,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    saldo_anterior numeric(12,2),
    saldo_posterior numeric(12,2),
    observaciones text,
    operacion_uuid uuid,
    movimiento_reversion_id bigint,
    CONSTRAINT movimientos_caja_bancos_tipo_movimiento_check CHECK (((tipo_movimiento)::text = ANY (ARRAY[('ingreso'::character varying)::text, ('egreso'::character varying)::text])))
);


ALTER TABLE finanzas.movimientos_caja_bancos OWNER TO neondb_owner;






CREATE SEQUENCE finanzas.movimientos_caja_bancos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNED BY finanzas.movimientos_caja_bancos.id;







CREATE TABLE general.almacenes (
    id bigint NOT NULL,
    empresa_id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(100) NOT NULL,
    direccion character varying(250),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE general.almacenes OWNER TO neondb_owner;






CREATE SEQUENCE general.almacenes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.almacenes_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE general.almacenes_id_seq OWNED BY general.almacenes.id;







CREATE TABLE general.canteras (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    ubicacion character varying(250),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE general.canteras OWNER TO neondb_owner;






CREATE SEQUENCE general.canteras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.canteras_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE general.canteras_id_seq OWNED BY general.canteras.id;







CREATE TABLE general.empresas (
    id bigint NOT NULL,
    ruc character varying(11) NOT NULL,
    razon_social character varying(200) NOT NULL,
    nombre_comercial character varying(150),
    direccion_fiscal character varying(250),
    telefono character varying(20),
    email character varying(150),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE general.empresas OWNER TO neondb_owner;






CREATE SEQUENCE general.empresas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.empresas_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE general.empresas_id_seq OWNED BY general.empresas.id;







CREATE TABLE general.unidades_medida (
    id bigint NOT NULL,
    codigo character varying(10) NOT NULL,
    nombre character varying(50) NOT NULL
);


ALTER TABLE general.unidades_medida OWNER TO neondb_owner;






CREATE SEQUENCE general.unidades_medida_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.unidades_medida_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE general.unidades_medida_id_seq OWNED BY general.unidades_medida.id;







CREATE TABLE inventario.ajuste_detalle (
    id bigint NOT NULL,
    ajuste_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    naturaleza character varying(10) NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    CONSTRAINT ajuste_detalle_cantidad_check CHECK ((cantidad > (0)::numeric)),
    CONSTRAINT ajuste_detalle_naturaleza_check CHECK (((naturaleza)::text = ANY (ARRAY[('entrada'::character varying)::text, ('salida'::character varying)::text])))
);


ALTER TABLE inventario.ajuste_detalle OWNER TO neondb_owner;






ALTER TABLE inventario.ajuste_detalle ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME inventario.ajuste_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);







CREATE TABLE inventario.ajustes_inventario (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    motivo character varying(100) NOT NULL,
    observaciones text,
    usuario_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.ajustes_inventario OWNER TO neondb_owner;






ALTER TABLE inventario.ajustes_inventario ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME inventario.ajustes_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);







CREATE TABLE inventario.categorias_producto (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    tipo character varying(30),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT categorias_producto_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('materia_prima'::character varying)::text, ('producto_terminado'::character varying)::text, ('agregado'::character varying)::text, ('insumo'::character varying)::text, ('repuesto'::character varying)::text])))
);


ALTER TABLE inventario.categorias_producto OWNER TO neondb_owner;






CREATE SEQUENCE inventario.categorias_producto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.categorias_producto_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.categorias_producto_id_seq OWNED BY inventario.categorias_producto.id;







CREATE TABLE inventario.kardex_inventario (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    tipo_movimiento_id bigint NOT NULL,
    fecha timestamp without time zone DEFAULT now() NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    saldo_cantidad numeric(14,3),
    documento_referencia character varying(50),
    origen_tabla character varying(50) NOT NULL,
    origen_id bigint NOT NULL,
    usuario_id bigint,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.kardex_inventario OWNER TO neondb_owner;






CREATE SEQUENCE inventario.kardex_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNED BY inventario.kardex_inventario.id;







CREATE TABLE inventario.productos (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    nombre character varying(150) NOT NULL,
    categoria_id bigint,
    unidad_medida_id bigint NOT NULL,
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.productos OWNER TO neondb_owner;






CREATE SEQUENCE inventario.productos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.productos_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.productos_id_seq OWNED BY inventario.productos.id;







CREATE TABLE inventario.stock_almacen (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) DEFAULT 0 NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.stock_almacen OWNER TO neondb_owner;






CREATE SEQUENCE inventario.stock_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.stock_almacen_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.stock_almacen_id_seq OWNED BY inventario.stock_almacen.id;







CREATE TABLE inventario.tipos_movimiento_inventario (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(80) NOT NULL,
    naturaleza character varying(10) NOT NULL,
    CONSTRAINT tipos_movimiento_inventario_naturaleza_check CHECK (((naturaleza)::text = ANY (ARRAY[('entrada'::character varying)::text, ('salida'::character varying)::text])))
);


ALTER TABLE inventario.tipos_movimiento_inventario OWNER TO neondb_owner;






CREATE SEQUENCE inventario.tipos_movimiento_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNED BY inventario.tipos_movimiento_inventario.id;







CREATE TABLE inventario.transferencia_detalle (
    id bigint NOT NULL,
    transferencia_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL
);


ALTER TABLE inventario.transferencia_detalle OWNER TO neondb_owner;






CREATE SEQUENCE inventario.transferencia_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNED BY inventario.transferencia_detalle.id;







CREATE TABLE inventario.transferencias_almacen (
    id bigint NOT NULL,
    almacen_origen_id bigint NOT NULL,
    almacen_destino_id bigint NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    usuario_id bigint,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT transferencias_almacen_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('en_transito'::character varying)::text, ('completada'::character varying)::text, ('anulada'::character varying)::text])))
);


ALTER TABLE inventario.transferencias_almacen OWNER TO neondb_owner;






CREATE SEQUENCE inventario.transferencias_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNED BY inventario.transferencias_almacen.id;







CREATE TABLE maquinaria.maquinas (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    tipo_maquina_id bigint NOT NULL,
    marca character varying(50),
    modelo character varying(50),
    anio_fabricacion integer,
    placa character varying(20),
    numero_serie character varying(50),
    horometro_actual numeric(10,2) DEFAULT 0,
    kilometraje_actual numeric(10,2) DEFAULT 0,
    estado character varying(20) DEFAULT 'disponible'::character varying NOT NULL,
    fecha_adquisicion date,
    valor_adquisicion numeric(12,2),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT maquinas_estado_check CHECK (((estado)::text = ANY (ARRAY[('disponible'::character varying)::text, ('alquilada'::character varying)::text, ('mantenimiento'::character varying)::text, ('inactiva'::character varying)::text])))
);


ALTER TABLE maquinaria.maquinas OWNER TO neondb_owner;






CREATE SEQUENCE maquinaria.maquinas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.maquinas_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE maquinaria.maquinas_id_seq OWNED BY maquinaria.maquinas.id;







CREATE TABLE maquinaria.tipos_maquina (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL
);


ALTER TABLE maquinaria.tipos_maquina OWNER TO neondb_owner;






CREATE SEQUENCE maquinaria.tipos_maquina_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNED BY maquinaria.tipos_maquina.id;







CREATE TABLE produccion.produccion_consumo (
    id bigint NOT NULL,
    produccion_detalle_id bigint NOT NULL,
    insumo_id bigint NOT NULL,
    cantidad_consumida numeric(14,4) NOT NULL
);


ALTER TABLE produccion.produccion_consumo OWNER TO neondb_owner;






CREATE SEQUENCE produccion.produccion_consumo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNED BY produccion.produccion_consumo.id;







CREATE TABLE produccion.produccion_detalle (
    id bigint NOT NULL,
    registro_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad_buena integer DEFAULT 0 NOT NULL,
    cantidad_rechazada integer DEFAULT 0 NOT NULL,
    motivo_rechazo character varying(200),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE produccion.produccion_detalle OWNER TO neondb_owner;






CREATE SEQUENCE produccion.produccion_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNED BY produccion.produccion_detalle.id;







CREATE TABLE produccion.registros_produccion (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    fecha date,
    responsable_id bigint,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    usuario_id bigint,
    horas numeric(6,2) DEFAULT 0 NOT NULL,
    CONSTRAINT registros_produccion_horas_check CHECK ((horas >= (0)::numeric))
);


ALTER TABLE produccion.registros_produccion OWNER TO neondb_owner;















CREATE SEQUENCE produccion.registros_produccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.registros_produccion_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE produccion.registros_produccion_id_seq OWNED BY produccion.registros_produccion.id;







CREATE TABLE rrhh.adelantos_sueldo (
    id bigint NOT NULL,
    empleado_id bigint NOT NULL,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    monto numeric(10,2) NOT NULL,
    motivo character varying(200),
    estado character varying(20) DEFAULT 'pendiente'::character varying NOT NULL,
    planilla_detalle_id bigint,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT adelantos_sueldo_estado_check CHECK (((estado)::text = ANY (ARRAY[('pendiente'::character varying)::text, ('descontado'::character varying)::text, ('anulado'::character varying)::text])))
);


ALTER TABLE rrhh.adelantos_sueldo OWNER TO neondb_owner;






CREATE SEQUENCE rrhh.adelantos_sueldo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNED BY rrhh.adelantos_sueldo.id;







CREATE TABLE rrhh.cargos (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    sueldo_referencial numeric(10,2)
);


ALTER TABLE rrhh.cargos OWNER TO neondb_owner;






CREATE SEQUENCE rrhh.cargos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.cargos_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.cargos_id_seq OWNED BY rrhh.cargos.id;







CREATE TABLE rrhh.conceptos_planilla (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(100) NOT NULL,
    tipo character varying(15) NOT NULL,
    afecta_essalud boolean DEFAULT false NOT NULL,
    afecta_renta boolean DEFAULT false NOT NULL,
    CONSTRAINT conceptos_planilla_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('ingreso'::character varying)::text, ('descuento'::character varying)::text, ('aporte'::character varying)::text])))
);


ALTER TABLE rrhh.conceptos_planilla OWNER TO neondb_owner;






CREATE SEQUENCE rrhh.conceptos_planilla_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNED BY rrhh.conceptos_planilla.id;







CREATE TABLE rrhh.planilla_detalle (
    id bigint NOT NULL,
    planilla_id bigint NOT NULL,
    empleado_id bigint NOT NULL,
    sueldo_base numeric(10,2),
    total_ingresos numeric(10,2) DEFAULT 0 NOT NULL,
    total_descuentos numeric(10,2) DEFAULT 0 NOT NULL,
    neto_pagar numeric(10,2) DEFAULT 0 NOT NULL,
    dias_trabajados integer,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE rrhh.planilla_detalle OWNER TO neondb_owner;






CREATE TABLE rrhh.planilla_detalle_conceptos (
    id bigint NOT NULL,
    planilla_detalle_id bigint NOT NULL,
    concepto_id bigint NOT NULL,
    monto numeric(10,2) NOT NULL
);


ALTER TABLE rrhh.planilla_detalle_conceptos OWNER TO neondb_owner;






CREATE SEQUENCE rrhh.planilla_detalle_conceptos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNED BY rrhh.planilla_detalle_conceptos.id;







CREATE SEQUENCE rrhh.planilla_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNED BY rrhh.planilla_detalle.id;







CREATE TABLE rrhh.planillas (
    id bigint NOT NULL,
    periodo character varying(7) NOT NULL,
    fecha_pago date,
    almacen_id bigint NOT NULL,
    estado character varying(20) DEFAULT 'borrador'::character varying NOT NULL,
    total_ingresos numeric(12,2) DEFAULT 0 NOT NULL,
    total_descuentos numeric(12,2) DEFAULT 0 NOT NULL,
    total_neto numeric(12,2) DEFAULT 0 NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT planillas_estado_check CHECK (((estado)::text = ANY (ARRAY[('borrador'::character varying)::text, ('procesada'::character varying)::text, ('pagada'::character varying)::text, ('anulada'::character varying)::text])))
);


ALTER TABLE rrhh.planillas OWNER TO neondb_owner;






CREATE SEQUENCE rrhh.planillas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planillas_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE rrhh.planillas_id_seq OWNED BY rrhh.planillas.id;







CREATE TABLE seguridad.roles (
    id bigint NOT NULL,
    nombre character varying(50) NOT NULL,
    descripcion character varying(200)
);


ALTER TABLE seguridad.roles OWNER TO neondb_owner;






CREATE SEQUENCE seguridad.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.roles_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE seguridad.roles_id_seq OWNED BY seguridad.roles.id;







CREATE TABLE seguridad.usuarios (
    id bigint NOT NULL,
    empleado_id bigint,
    role_id bigint,
    username character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    email character varying(150),
    activo boolean DEFAULT true NOT NULL,
    ultimo_acceso timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE seguridad.usuarios OWNER TO neondb_owner;






CREATE SEQUENCE seguridad.usuarios_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.usuarios_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE seguridad.usuarios_id_seq OWNED BY seguridad.usuarios.id;







CREATE TABLE terceros.clientes (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    codigo_cliente character varying(20),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.clientes OWNER TO neondb_owner;






CREATE SEQUENCE terceros.clientes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.clientes_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE terceros.clientes_id_seq OWNED BY terceros.clientes.id;







CREATE TABLE terceros.empleados (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    cargo_id bigint,
    fecha_ingreso date,
    fecha_cese date,
    tipo_contrato character varying(30),
    sueldo_base numeric(10,2),
    cuenta_bancaria character varying(30),
    banco character varying(50),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT empleados_tipo_contrato_check CHECK (((tipo_contrato)::text = ANY (ARRAY[('planilla'::character varying)::text, ('recibo_honorarios'::character varying)::text, ('temporal'::character varying)::text])))
);


ALTER TABLE terceros.empleados OWNER TO neondb_owner;






CREATE SEQUENCE terceros.empleados_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.empleados_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE terceros.empleados_id_seq OWNED BY terceros.empleados.id;







CREATE TABLE terceros.personas (
    id bigint NOT NULL,
    tipo_documento character varying(10),
    numero_documento character varying(15),
    nombre_completo character varying(150) NOT NULL,
    razon_social character varying(200),
    nombre_comercial character varying(150),
    direccion character varying(250),
    distrito character varying(100),
    provincia character varying(100),
    departamento character varying(100),
    telefono character varying(20),
    email character varying(150),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.personas OWNER TO neondb_owner;






CREATE SEQUENCE terceros.personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.personas_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE terceros.personas_id_seq OWNED BY terceros.personas.id;







CREATE TABLE terceros.proveedores (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    categoria character varying(50),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.proveedores OWNER TO neondb_owner;






CREATE SEQUENCE terceros.proveedores_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.proveedores_id_seq OWNER TO neondb_owner;







ALTER SEQUENCE terceros.proveedores_id_seq OWNED BY terceros.proveedores.id;







ALTER TABLE ONLY comercial.compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.compra_detalle_id_seq'::regclass);







ALTER TABLE ONLY comercial.compras ALTER COLUMN id SET DEFAULT nextval('comercial.compras_id_seq'::regclass);







ALTER TABLE ONLY comercial.devolucion_compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_compra_detalle_id_seq'::regclass);







ALTER TABLE ONLY comercial.devolucion_venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_venta_detalle_id_seq'::regclass);







ALTER TABLE ONLY comercial.devoluciones_compra ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_compra_id_seq'::regclass);







ALTER TABLE ONLY comercial.devoluciones_venta ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_venta_id_seq'::regclass);







ALTER TABLE ONLY comercial.venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.venta_detalle_id_seq'::regclass);







ALTER TABLE ONLY comercial.ventas ALTER COLUMN id SET DEFAULT nextval('comercial.ventas_id_seq'::regclass);







ALTER TABLE ONLY extraccion.registros_extraccion ALTER COLUMN id SET DEFAULT nextval('extraccion.registros_extraccion_id_seq'::regclass);







ALTER TABLE ONLY finanzas.categorias_gasto ALTER COLUMN id SET DEFAULT nextval('finanzas.categorias_gasto_id_seq'::regclass);







ALTER TABLE ONLY finanzas.cuentas_financieras ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_financieras_id_seq'::regclass);







ALTER TABLE ONLY finanzas.cuentas_por_cobrar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_cobrar_id_seq'::regclass);







ALTER TABLE ONLY finanzas.cuentas_por_pagar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_pagar_id_seq'::regclass);







ALTER TABLE ONLY finanzas.gasto_detalle ALTER COLUMN id SET DEFAULT nextval('finanzas.gasto_detalle_id_seq'::regclass);







ALTER TABLE ONLY finanzas.gastos ALTER COLUMN id SET DEFAULT nextval('finanzas.gastos_id_seq'::regclass);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos ALTER COLUMN id SET DEFAULT nextval('finanzas.movimientos_caja_bancos_id_seq'::regclass);







ALTER TABLE ONLY general.almacenes ALTER COLUMN id SET DEFAULT nextval('general.almacenes_id_seq'::regclass);







ALTER TABLE ONLY general.canteras ALTER COLUMN id SET DEFAULT nextval('general.canteras_id_seq'::regclass);







ALTER TABLE ONLY general.empresas ALTER COLUMN id SET DEFAULT nextval('general.empresas_id_seq'::regclass);







ALTER TABLE ONLY general.unidades_medida ALTER COLUMN id SET DEFAULT nextval('general.unidades_medida_id_seq'::regclass);







ALTER TABLE ONLY inventario.categorias_producto ALTER COLUMN id SET DEFAULT nextval('inventario.categorias_producto_id_seq'::regclass);







ALTER TABLE ONLY inventario.kardex_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.kardex_inventario_id_seq'::regclass);







ALTER TABLE ONLY inventario.productos ALTER COLUMN id SET DEFAULT nextval('inventario.productos_id_seq'::regclass);







ALTER TABLE ONLY inventario.stock_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.stock_almacen_id_seq'::regclass);







ALTER TABLE ONLY inventario.tipos_movimiento_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.tipos_movimiento_inventario_id_seq'::regclass);







ALTER TABLE ONLY inventario.transferencia_detalle ALTER COLUMN id SET DEFAULT nextval('inventario.transferencia_detalle_id_seq'::regclass);







ALTER TABLE ONLY inventario.transferencias_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.transferencias_almacen_id_seq'::regclass);







ALTER TABLE ONLY maquinaria.maquinas ALTER COLUMN id SET DEFAULT nextval('maquinaria.maquinas_id_seq'::regclass);







ALTER TABLE ONLY maquinaria.tipos_maquina ALTER COLUMN id SET DEFAULT nextval('maquinaria.tipos_maquina_id_seq'::regclass);







ALTER TABLE ONLY produccion.produccion_consumo ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_consumo_id_seq'::regclass);







ALTER TABLE ONLY produccion.produccion_detalle ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_detalle_id_seq'::regclass);







ALTER TABLE ONLY produccion.registros_produccion ALTER COLUMN id SET DEFAULT nextval('produccion.registros_produccion_id_seq'::regclass);







ALTER TABLE ONLY rrhh.adelantos_sueldo ALTER COLUMN id SET DEFAULT nextval('rrhh.adelantos_sueldo_id_seq'::regclass);







ALTER TABLE ONLY rrhh.cargos ALTER COLUMN id SET DEFAULT nextval('rrhh.cargos_id_seq'::regclass);







ALTER TABLE ONLY rrhh.conceptos_planilla ALTER COLUMN id SET DEFAULT nextval('rrhh.conceptos_planilla_id_seq'::regclass);







ALTER TABLE ONLY rrhh.planilla_detalle ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_id_seq'::regclass);







ALTER TABLE ONLY rrhh.planilla_detalle_conceptos ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_conceptos_id_seq'::regclass);







ALTER TABLE ONLY rrhh.planillas ALTER COLUMN id SET DEFAULT nextval('rrhh.planillas_id_seq'::regclass);







ALTER TABLE ONLY seguridad.roles ALTER COLUMN id SET DEFAULT nextval('seguridad.roles_id_seq'::regclass);







ALTER TABLE ONLY seguridad.usuarios ALTER COLUMN id SET DEFAULT nextval('seguridad.usuarios_id_seq'::regclass);







ALTER TABLE ONLY terceros.clientes ALTER COLUMN id SET DEFAULT nextval('terceros.clientes_id_seq'::regclass);







ALTER TABLE ONLY terceros.empleados ALTER COLUMN id SET DEFAULT nextval('terceros.empleados_id_seq'::regclass);







ALTER TABLE ONLY terceros.personas ALTER COLUMN id SET DEFAULT nextval('terceros.personas_id_seq'::regclass);







ALTER TABLE ONLY terceros.proveedores ALTER COLUMN id SET DEFAULT nextval('terceros.proveedores_id_seq'::regclass);







ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_compra_detal_key UNIQUE (devolucion_compra_id, compra_detalle_id);







ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_linea_uk UNIQUE (devolucion_venta_id, venta_detalle_id);







ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_pkey PRIMARY KEY (id);







ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_registro_producto_uk UNIQUE (registro_id, producto_id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_nombre_key UNIQUE (nombre);







ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_pkey PRIMARY KEY (id);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_pkey PRIMARY KEY (id);







ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_pkey PRIMARY KEY (id);







ALTER TABLE ONLY general.canteras
    ADD CONSTRAINT canteras_pkey PRIMARY KEY (id);







ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_pkey PRIMARY KEY (id);







ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_ruc_key UNIQUE (ruc);







ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_producto_key UNIQUE (ajuste_id, producto_id);







ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_nombre_key UNIQUE (nombre);







ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_producto_id_key UNIQUE (almacen_id, producto_id);







ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_pkey PRIMARY KEY (id);







ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_pkey PRIMARY KEY (id);







ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_nombre_key UNIQUE (nombre);







ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_pkey PRIMARY KEY (id);







ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_pkey PRIMARY KEY (id);







ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_nombre_key UNIQUE (nombre);







ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_codigo_key UNIQUE (codigo);







ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_pkey PRIMARY KEY (id);







ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_periodo_almacen_id_key UNIQUE (periodo, almacen_id);







ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_pkey PRIMARY KEY (id);







ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_nombre_key UNIQUE (nombre);







ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);







ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id);







ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_username_key UNIQUE (username);







ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_codigo_cliente_key UNIQUE (codigo_cliente);







ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_key UNIQUE (persona_id);







ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id);







ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_key UNIQUE (persona_id);







ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id);







ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_pkey PRIMARY KEY (id);







ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_tipo_documento_numero_documento_key UNIQUE (tipo_documento, numero_documento);







ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_key UNIQUE (persona_id);







ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id);







CREATE UNIQUE INDEX compras_documento_proveedor_uk ON comercial.compras USING btree (proveedor_id, tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);







CREATE INDEX devolucion_compra_detalle_original_idx ON comercial.devolucion_compra_detalle USING btree (compra_detalle_id);







CREATE INDEX devolucion_venta_detalle_venta_detalle_idx ON comercial.devolucion_venta_detalle USING btree (venta_detalle_id);







CREATE INDEX devoluciones_compra_compra_fecha_idx ON comercial.devoluciones_compra USING btree (compra_id, fecha DESC, id DESC);







CREATE UNIQUE INDEX devoluciones_venta_codigo_uk ON comercial.devoluciones_venta USING btree (codigo);







CREATE INDEX devoluciones_venta_venta_fecha_idx ON comercial.devoluciones_venta USING btree (venta_id, fecha DESC, id DESC);







CREATE UNIQUE INDEX ventas_codigo_uk ON comercial.ventas USING btree (codigo);







CREATE UNIQUE INDEX ventas_documento_uk ON comercial.ventas USING btree (tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);







CREATE UNIQUE INDEX cuentas_por_cobrar_venta_uk ON finanzas.cuentas_por_cobrar USING btree (venta_id);







CREATE UNIQUE INDEX cuentas_por_pagar_compra_uk ON finanzas.cuentas_por_pagar USING btree (compra_id) WHERE (compra_id IS NOT NULL);







CREATE UNIQUE INDEX cuentas_por_pagar_gasto_uk ON finanzas.cuentas_por_pagar USING btree (gasto_id) WHERE (gasto_id IS NOT NULL);







CREATE UNIQUE INDEX gastos_codigo_uk ON finanzas.gastos USING btree (codigo);







CREATE UNIQUE INDEX gastos_documento_proveedor_uk ON finanzas.gastos USING btree (COALESCE(proveedor_id, (0)::bigint), COALESCE(tipo_documento, ''::character varying), numero_documento) WHERE (numero_documento IS NOT NULL);







CREATE INDEX movimientos_caja_bancos_almacen_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (almacen_id, fecha DESC, id DESC);







CREATE INDEX movimientos_caja_bancos_cuenta_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (cuenta_financiera_id, fecha DESC, id DESC);







CREATE INDEX movimientos_caja_bancos_operacion_uuid_idx ON finanzas.movimientos_caja_bancos USING btree (operacion_uuid) WHERE (operacion_uuid IS NOT NULL);







CREATE UNIQUE INDEX movimientos_caja_bancos_reversion_uk ON finanzas.movimientos_caja_bancos USING btree (movimiento_reversion_id) WHERE (movimiento_reversion_id IS NOT NULL);







CREATE INDEX ajustes_inventario_fecha_idx ON inventario.ajustes_inventario USING btree (fecha DESC);







ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);







ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_comprador_id_fkey FOREIGN KEY (comprador_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);







ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_compra_detalle_id_fkey FOREIGN KEY (compra_detalle_id) REFERENCES comercial.compra_detalle(id);







ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_fkey FOREIGN KEY (devolucion_compra_id) REFERENCES comercial.devoluciones_compra(id);







ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_devolucion_venta_id_fkey FOREIGN KEY (devolucion_venta_id) REFERENCES comercial.devoluciones_venta(id);







ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_venta_detalle_id_fkey FOREIGN KEY (venta_detalle_id) REFERENCES comercial.venta_detalle(id);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);







ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);







ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);







ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_maquinaria_id_fkey FOREIGN KEY (maquinaria_id) REFERENCES maquinaria.maquinas(id);







ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);







ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES terceros.clientes(id);







ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_vendedor_id_fkey FOREIGN KEY (vendedor_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES extraccion.registros_extraccion(id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_cantera_id_fkey FOREIGN KEY (cantera_id) REFERENCES general.canteras(id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_maquina_id_fkey FOREIGN KEY (maquina_id) REFERENCES maquinaria.maquinas(id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_operador_id_fkey FOREIGN KEY (operador_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);







ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);







ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);







ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);







ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_categoria_gasto_id_fkey FOREIGN KEY (categoria_gasto_id) REFERENCES finanzas.categorias_gasto(id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_reversion_fk FOREIGN KEY (movimiento_reversion_id) REFERENCES finanzas.movimientos_caja_bancos(id);







ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_empresa_id_fkey FOREIGN KEY (empresa_id) REFERENCES general.empresas(id);







ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_id_fkey FOREIGN KEY (ajuste_id) REFERENCES inventario.ajustes_inventario(id);







ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_tipo_movimiento_id_fkey FOREIGN KEY (tipo_movimiento_id) REFERENCES inventario.tipos_movimiento_inventario(id);







ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES inventario.categorias_producto(id);







ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_unidad_medida_id_fkey FOREIGN KEY (unidad_medida_id) REFERENCES general.unidades_medida(id);







ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_transferencia_id_fkey FOREIGN KEY (transferencia_id) REFERENCES inventario.transferencias_almacen(id);







ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_origen_id_fkey FOREIGN KEY (almacen_origen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_tipo_maquina_id_fkey FOREIGN KEY (tipo_maquina_id) REFERENCES maquinaria.tipos_maquina(id);







ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_insumo_id_fkey FOREIGN KEY (insumo_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_produccion_detalle_id_fkey FOREIGN KEY (produccion_detalle_id) REFERENCES produccion.produccion_detalle(id);







ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);







ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES produccion.registros_produccion(id);







ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_responsable_id_fkey FOREIGN KEY (responsable_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);







ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);







ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_concepto_id_fkey FOREIGN KEY (concepto_id) REFERENCES rrhh.conceptos_planilla(id);







ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);







ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_planilla_id_fkey FOREIGN KEY (planilla_id) REFERENCES rrhh.planillas(id);







ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);







ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);







ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_role_id_fkey FOREIGN KEY (role_id) REFERENCES seguridad.roles(id);







ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);







ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_cargo_id_fkey FOREIGN KEY (cargo_id) REFERENCES rrhh.cargos(id);







ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);







ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);







ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON SEQUENCES TO neon_superuser WITH GRANT OPTION;







ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON TABLES TO neon_superuser WITH GRANT OPTION;








\unrestrict ieokVgB4FpXNOW2clQJGMeKk1SPL18GIg0Ntf3OjnBHiYtNcec4ww6nin7jliNY

