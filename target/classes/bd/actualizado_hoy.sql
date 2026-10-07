--
-- PostgreSQL database dump
--

\restrict ieokVgB4FpXNOW2clQJGMeKk1SPL18GIg0Ntf3OjnBHiYtNcec4ww6nin7jliNY

-- Dumped from database version 18.6 (c021049)
-- Dumped by pg_dump version 18.4

-- Started on 2026-10-06 21:10:24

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

--
-- TOC entry 6 (class 2615 OID 25841)
-- Name: comercial; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA comercial;


ALTER SCHEMA comercial OWNER TO neondb_owner;

--
-- TOC entry 7 (class 2615 OID 25842)
-- Name: extraccion; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA extraccion;


ALTER SCHEMA extraccion OWNER TO neondb_owner;

--
-- TOC entry 8 (class 2615 OID 25843)
-- Name: finanzas; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA finanzas;


ALTER SCHEMA finanzas OWNER TO neondb_owner;

--
-- TOC entry 9 (class 2615 OID 25844)
-- Name: general; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA general;


ALTER SCHEMA general OWNER TO neondb_owner;

--
-- TOC entry 10 (class 2615 OID 25845)
-- Name: inventario; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA inventario;


ALTER SCHEMA inventario OWNER TO neondb_owner;

--
-- TOC entry 11 (class 2615 OID 25846)
-- Name: maquinaria; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA maquinaria;


ALTER SCHEMA maquinaria OWNER TO neondb_owner;

--
-- TOC entry 12 (class 2615 OID 25847)
-- Name: produccion; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA produccion;


ALTER SCHEMA produccion OWNER TO neondb_owner;

--
-- TOC entry 13 (class 2615 OID 25848)
-- Name: rrhh; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA rrhh;


ALTER SCHEMA rrhh OWNER TO neondb_owner;

--
-- TOC entry 14 (class 2615 OID 25849)
-- Name: seguridad; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA seguridad;


ALTER SCHEMA seguridad OWNER TO neondb_owner;

--
-- TOC entry 15 (class 2615 OID 25850)
-- Name: terceros; Type: SCHEMA; Schema: -; Owner: neondb_owner
--

CREATE SCHEMA terceros;


ALTER SCHEMA terceros OWNER TO neondb_owner;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 229 (class 1259 OID 25851)
-- Name: compra_detalle; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

CREATE TABLE comercial.compra_detalle (
    id bigint NOT NULL,
    compra_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    costo_unitario numeric(10,4) NOT NULL,
    subtotal numeric(12,2) NOT NULL
);


ALTER TABLE comercial.compra_detalle OWNER TO neondb_owner;

--
-- TOC entry 230 (class 1259 OID 25860)
-- Name: compra_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.compra_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compra_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4095 (class 0 OID 0)
-- Dependencies: 230
-- Name: compra_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.compra_detalle_id_seq OWNED BY comercial.compra_detalle.id;


--
-- TOC entry 231 (class 1259 OID 25861)
-- Name: compras; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 232 (class 1259 OID 25888)
-- Name: compras_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.compras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compras_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4096 (class 0 OID 0)
-- Dependencies: 232
-- Name: compras_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.compras_id_seq OWNED BY comercial.compras.id;


--
-- TOC entry 233 (class 1259 OID 25889)
-- Name: devolucion_compra_detalle; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 234 (class 1259 OID 25902)
-- Name: devolucion_compra_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.devolucion_compra_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devolucion_compra_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4097 (class 0 OID 0)
-- Dependencies: 234
-- Name: devolucion_compra_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.devolucion_compra_detalle_id_seq OWNED BY comercial.devolucion_compra_detalle.id;


--
-- TOC entry 235 (class 1259 OID 25903)
-- Name: devolucion_venta_detalle; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 236 (class 1259 OID 25916)
-- Name: devolucion_venta_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.devolucion_venta_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devolucion_venta_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4098 (class 0 OID 0)
-- Dependencies: 236
-- Name: devolucion_venta_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.devolucion_venta_detalle_id_seq OWNED BY comercial.devolucion_venta_detalle.id;


--
-- TOC entry 237 (class 1259 OID 25917)
-- Name: devoluciones_compra; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 238 (class 1259 OID 25941)
-- Name: devoluciones_compra_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.devoluciones_compra_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devoluciones_compra_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4099 (class 0 OID 0)
-- Dependencies: 238
-- Name: devoluciones_compra_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.devoluciones_compra_id_seq OWNED BY comercial.devoluciones_compra.id;


--
-- TOC entry 239 (class 1259 OID 25942)
-- Name: devoluciones_venta; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 240 (class 1259 OID 25968)
-- Name: devoluciones_venta_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.devoluciones_venta_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.devoluciones_venta_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4100 (class 0 OID 0)
-- Dependencies: 240
-- Name: devoluciones_venta_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.devoluciones_venta_id_seq OWNED BY comercial.devoluciones_venta.id;


--
-- TOC entry 241 (class 1259 OID 25969)
-- Name: venta_detalle; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 242 (class 1259 OID 25974)
-- Name: venta_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.venta_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.venta_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4101 (class 0 OID 0)
-- Dependencies: 242
-- Name: venta_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.venta_detalle_id_seq OWNED BY comercial.venta_detalle.id;


--
-- TOC entry 243 (class 1259 OID 25975)
-- Name: ventas; Type: TABLE; Schema: comercial; Owner: neondb_owner
--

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

--
-- TOC entry 244 (class 1259 OID 26005)
-- Name: ventas_id_seq; Type: SEQUENCE; Schema: comercial; Owner: neondb_owner
--

CREATE SEQUENCE comercial.ventas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.ventas_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4102 (class 0 OID 0)
-- Dependencies: 244
-- Name: ventas_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.ventas_id_seq OWNED BY comercial.ventas.id;


--
-- TOC entry 322 (class 1259 OID 40961)
-- Name: extraccion_detalle; Type: TABLE; Schema: extraccion; Owner: neondb_owner
--

CREATE TABLE extraccion.extraccion_detalle (
    id bigint NOT NULL,
    registro_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad_extraida numeric(14,3) NOT NULL,
    CONSTRAINT extraccion_detalle_cantidad_extraida_check CHECK ((cantidad_extraida > (0)::numeric))
);


ALTER TABLE extraccion.extraccion_detalle OWNER TO neondb_owner;

--
-- TOC entry 321 (class 1259 OID 40960)
-- Name: extraccion_detalle_id_seq; Type: SEQUENCE; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE extraccion.extraccion_detalle ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME extraccion.extraccion_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 245 (class 1259 OID 26006)
-- Name: registros_extraccion; Type: TABLE; Schema: extraccion; Owner: neondb_owner
--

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

--
-- TOC entry 246 (class 1259 OID 26020)
-- Name: registros_extraccion_id_seq; Type: SEQUENCE; Schema: extraccion; Owner: neondb_owner
--

CREATE SEQUENCE extraccion.registros_extraccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4103 (class 0 OID 0)
-- Dependencies: 246
-- Name: registros_extraccion_id_seq; Type: SEQUENCE OWNED BY; Schema: extraccion; Owner: neondb_owner
--

ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNED BY extraccion.registros_extraccion.id;


--
-- TOC entry 247 (class 1259 OID 26021)
-- Name: categorias_gasto; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

CREATE TABLE finanzas.categorias_gasto (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    tipo character varying(30),
    CONSTRAINT categorias_gasto_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('produccion'::character varying)::text, ('extraccion'::character varying)::text, ('administrativo'::character varying)::text, ('maquinaria'::character varying)::text, ('otro'::character varying)::text])))
);


ALTER TABLE finanzas.categorias_gasto OWNER TO neondb_owner;

--
-- TOC entry 248 (class 1259 OID 26027)
-- Name: categorias_gasto_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.categorias_gasto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4104 (class 0 OID 0)
-- Dependencies: 248
-- Name: categorias_gasto_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNED BY finanzas.categorias_gasto.id;


--
-- TOC entry 249 (class 1259 OID 26028)
-- Name: cuentas_financieras; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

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

--
-- TOC entry 250 (class 1259 OID 26041)
-- Name: cuentas_financieras_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.cuentas_financieras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4105 (class 0 OID 0)
-- Dependencies: 250
-- Name: cuentas_financieras_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNED BY finanzas.cuentas_financieras.id;


--
-- TOC entry 251 (class 1259 OID 26042)
-- Name: cuentas_por_cobrar; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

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

--
-- TOC entry 252 (class 1259 OID 26057)
-- Name: cuentas_por_cobrar_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.cuentas_por_cobrar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4106 (class 0 OID 0)
-- Dependencies: 252
-- Name: cuentas_por_cobrar_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNED BY finanzas.cuentas_por_cobrar.id;


--
-- TOC entry 253 (class 1259 OID 26058)
-- Name: cuentas_por_pagar; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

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

--
-- TOC entry 254 (class 1259 OID 26073)
-- Name: cuentas_por_pagar_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.cuentas_por_pagar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4107 (class 0 OID 0)
-- Dependencies: 254
-- Name: cuentas_por_pagar_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNED BY finanzas.cuentas_por_pagar.id;


--
-- TOC entry 255 (class 1259 OID 26074)
-- Name: gasto_detalle; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

CREATE TABLE finanzas.gasto_detalle (
    id bigint NOT NULL,
    gasto_id bigint NOT NULL,
    descripcion character varying(200),
    cantidad numeric(10,2) DEFAULT 1,
    monto numeric(12,2) NOT NULL
);


ALTER TABLE finanzas.gasto_detalle OWNER TO neondb_owner;

--
-- TOC entry 256 (class 1259 OID 26081)
-- Name: gasto_detalle_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.gasto_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4108 (class 0 OID 0)
-- Dependencies: 256
-- Name: gasto_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNED BY finanzas.gasto_detalle.id;


--
-- TOC entry 257 (class 1259 OID 26082)
-- Name: gastos; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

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

--
-- TOC entry 258 (class 1259 OID 26103)
-- Name: gastos_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.gastos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gastos_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4109 (class 0 OID 0)
-- Dependencies: 258
-- Name: gastos_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.gastos_id_seq OWNED BY finanzas.gastos.id;


--
-- TOC entry 259 (class 1259 OID 26104)
-- Name: movimientos_caja_bancos; Type: TABLE; Schema: finanzas; Owner: neondb_owner
--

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

--
-- TOC entry 260 (class 1259 OID 26119)
-- Name: movimientos_caja_bancos_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: neondb_owner
--

CREATE SEQUENCE finanzas.movimientos_caja_bancos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4110 (class 0 OID 0)
-- Dependencies: 260
-- Name: movimientos_caja_bancos_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: neondb_owner
--

ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNED BY finanzas.movimientos_caja_bancos.id;


--
-- TOC entry 261 (class 1259 OID 26120)
-- Name: almacenes; Type: TABLE; Schema: general; Owner: neondb_owner
--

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

--
-- TOC entry 262 (class 1259 OID 26131)
-- Name: almacenes_id_seq; Type: SEQUENCE; Schema: general; Owner: neondb_owner
--

CREATE SEQUENCE general.almacenes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.almacenes_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4111 (class 0 OID 0)
-- Dependencies: 262
-- Name: almacenes_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: neondb_owner
--

ALTER SEQUENCE general.almacenes_id_seq OWNED BY general.almacenes.id;


--
-- TOC entry 263 (class 1259 OID 26132)
-- Name: canteras; Type: TABLE; Schema: general; Owner: neondb_owner
--

CREATE TABLE general.canteras (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    ubicacion character varying(250),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE general.canteras OWNER TO neondb_owner;

--
-- TOC entry 264 (class 1259 OID 26141)
-- Name: canteras_id_seq; Type: SEQUENCE; Schema: general; Owner: neondb_owner
--

CREATE SEQUENCE general.canteras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.canteras_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4112 (class 0 OID 0)
-- Dependencies: 264
-- Name: canteras_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: neondb_owner
--

ALTER SEQUENCE general.canteras_id_seq OWNED BY general.canteras.id;


--
-- TOC entry 265 (class 1259 OID 26142)
-- Name: empresas; Type: TABLE; Schema: general; Owner: neondb_owner
--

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

--
-- TOC entry 266 (class 1259 OID 26154)
-- Name: empresas_id_seq; Type: SEQUENCE; Schema: general; Owner: neondb_owner
--

CREATE SEQUENCE general.empresas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.empresas_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4113 (class 0 OID 0)
-- Dependencies: 266
-- Name: empresas_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: neondb_owner
--

ALTER SEQUENCE general.empresas_id_seq OWNED BY general.empresas.id;


--
-- TOC entry 267 (class 1259 OID 26155)
-- Name: unidades_medida; Type: TABLE; Schema: general; Owner: neondb_owner
--

CREATE TABLE general.unidades_medida (
    id bigint NOT NULL,
    codigo character varying(10) NOT NULL,
    nombre character varying(50) NOT NULL
);


ALTER TABLE general.unidades_medida OWNER TO neondb_owner;

--
-- TOC entry 268 (class 1259 OID 26161)
-- Name: unidades_medida_id_seq; Type: SEQUENCE; Schema: general; Owner: neondb_owner
--

CREATE SEQUENCE general.unidades_medida_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.unidades_medida_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4114 (class 0 OID 0)
-- Dependencies: 268
-- Name: unidades_medida_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: neondb_owner
--

ALTER SEQUENCE general.unidades_medida_id_seq OWNED BY general.unidades_medida.id;


--
-- TOC entry 269 (class 1259 OID 26162)
-- Name: ajuste_detalle; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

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

--
-- TOC entry 270 (class 1259 OID 26172)
-- Name: ajuste_detalle_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE inventario.ajuste_detalle ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME inventario.ajuste_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 271 (class 1259 OID 26173)
-- Name: ajustes_inventario; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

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

--
-- TOC entry 272 (class 1259 OID 26186)
-- Name: ajustes_inventario_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE inventario.ajustes_inventario ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME inventario.ajustes_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 273 (class 1259 OID 26187)
-- Name: categorias_producto; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

CREATE TABLE inventario.categorias_producto (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    tipo character varying(30),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT categorias_producto_tipo_check CHECK (((tipo)::text = ANY (ARRAY[('materia_prima'::character varying)::text, ('producto_terminado'::character varying)::text, ('agregado'::character varying)::text, ('insumo'::character varying)::text, ('repuesto'::character varying)::text])))
);


ALTER TABLE inventario.categorias_producto OWNER TO neondb_owner;

--
-- TOC entry 274 (class 1259 OID 26195)
-- Name: categorias_producto_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.categorias_producto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.categorias_producto_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4115 (class 0 OID 0)
-- Dependencies: 274
-- Name: categorias_producto_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.categorias_producto_id_seq OWNED BY inventario.categorias_producto.id;


--
-- TOC entry 275 (class 1259 OID 26196)
-- Name: kardex_inventario; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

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

--
-- TOC entry 276 (class 1259 OID 26212)
-- Name: kardex_inventario_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.kardex_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4116 (class 0 OID 0)
-- Dependencies: 276
-- Name: kardex_inventario_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNED BY inventario.kardex_inventario.id;


--
-- TOC entry 277 (class 1259 OID 26213)
-- Name: productos; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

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

--
-- TOC entry 278 (class 1259 OID 26224)
-- Name: productos_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.productos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.productos_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4117 (class 0 OID 0)
-- Dependencies: 278
-- Name: productos_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.productos_id_seq OWNED BY inventario.productos.id;


--
-- TOC entry 279 (class 1259 OID 26225)
-- Name: stock_almacen; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

CREATE TABLE inventario.stock_almacen (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) DEFAULT 0 NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.stock_almacen OWNER TO neondb_owner;

--
-- TOC entry 280 (class 1259 OID 26235)
-- Name: stock_almacen_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.stock_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.stock_almacen_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4118 (class 0 OID 0)
-- Dependencies: 280
-- Name: stock_almacen_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.stock_almacen_id_seq OWNED BY inventario.stock_almacen.id;


--
-- TOC entry 281 (class 1259 OID 26236)
-- Name: tipos_movimiento_inventario; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

CREATE TABLE inventario.tipos_movimiento_inventario (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(80) NOT NULL,
    naturaleza character varying(10) NOT NULL,
    CONSTRAINT tipos_movimiento_inventario_naturaleza_check CHECK (((naturaleza)::text = ANY (ARRAY[('entrada'::character varying)::text, ('salida'::character varying)::text])))
);


ALTER TABLE inventario.tipos_movimiento_inventario OWNER TO neondb_owner;

--
-- TOC entry 282 (class 1259 OID 26244)
-- Name: tipos_movimiento_inventario_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.tipos_movimiento_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4119 (class 0 OID 0)
-- Dependencies: 282
-- Name: tipos_movimiento_inventario_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNED BY inventario.tipos_movimiento_inventario.id;


--
-- TOC entry 283 (class 1259 OID 26245)
-- Name: transferencia_detalle; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

CREATE TABLE inventario.transferencia_detalle (
    id bigint NOT NULL,
    transferencia_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL
);


ALTER TABLE inventario.transferencia_detalle OWNER TO neondb_owner;

--
-- TOC entry 284 (class 1259 OID 26252)
-- Name: transferencia_detalle_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.transferencia_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4120 (class 0 OID 0)
-- Dependencies: 284
-- Name: transferencia_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNED BY inventario.transferencia_detalle.id;


--
-- TOC entry 285 (class 1259 OID 26253)
-- Name: transferencias_almacen; Type: TABLE; Schema: inventario; Owner: neondb_owner
--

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

--
-- TOC entry 286 (class 1259 OID 26268)
-- Name: transferencias_almacen_id_seq; Type: SEQUENCE; Schema: inventario; Owner: neondb_owner
--

CREATE SEQUENCE inventario.transferencias_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4121 (class 0 OID 0)
-- Dependencies: 286
-- Name: transferencias_almacen_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: neondb_owner
--

ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNED BY inventario.transferencias_almacen.id;


--
-- TOC entry 287 (class 1259 OID 26269)
-- Name: maquinas; Type: TABLE; Schema: maquinaria; Owner: neondb_owner
--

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

--
-- TOC entry 288 (class 1259 OID 26284)
-- Name: maquinas_id_seq; Type: SEQUENCE; Schema: maquinaria; Owner: neondb_owner
--

CREATE SEQUENCE maquinaria.maquinas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.maquinas_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4122 (class 0 OID 0)
-- Dependencies: 288
-- Name: maquinas_id_seq; Type: SEQUENCE OWNED BY; Schema: maquinaria; Owner: neondb_owner
--

ALTER SEQUENCE maquinaria.maquinas_id_seq OWNED BY maquinaria.maquinas.id;


--
-- TOC entry 289 (class 1259 OID 26285)
-- Name: tipos_maquina; Type: TABLE; Schema: maquinaria; Owner: neondb_owner
--

CREATE TABLE maquinaria.tipos_maquina (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL
);


ALTER TABLE maquinaria.tipos_maquina OWNER TO neondb_owner;

--
-- TOC entry 290 (class 1259 OID 26290)
-- Name: tipos_maquina_id_seq; Type: SEQUENCE; Schema: maquinaria; Owner: neondb_owner
--

CREATE SEQUENCE maquinaria.tipos_maquina_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4123 (class 0 OID 0)
-- Dependencies: 290
-- Name: tipos_maquina_id_seq; Type: SEQUENCE OWNED BY; Schema: maquinaria; Owner: neondb_owner
--

ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNED BY maquinaria.tipos_maquina.id;


--
-- TOC entry 291 (class 1259 OID 26291)
-- Name: produccion_consumo; Type: TABLE; Schema: produccion; Owner: neondb_owner
--

CREATE TABLE produccion.produccion_consumo (
    id bigint NOT NULL,
    produccion_detalle_id bigint NOT NULL,
    insumo_id bigint NOT NULL,
    cantidad_consumida numeric(14,4) NOT NULL
);


ALTER TABLE produccion.produccion_consumo OWNER TO neondb_owner;

--
-- TOC entry 292 (class 1259 OID 26298)
-- Name: produccion_consumo_id_seq; Type: SEQUENCE; Schema: produccion; Owner: neondb_owner
--

CREATE SEQUENCE produccion.produccion_consumo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4124 (class 0 OID 0)
-- Dependencies: 292
-- Name: produccion_consumo_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: neondb_owner
--

ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNED BY produccion.produccion_consumo.id;


--
-- TOC entry 293 (class 1259 OID 26299)
-- Name: produccion_detalle; Type: TABLE; Schema: produccion; Owner: neondb_owner
--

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

--
-- TOC entry 294 (class 1259 OID 26311)
-- Name: produccion_detalle_id_seq; Type: SEQUENCE; Schema: produccion; Owner: neondb_owner
--

CREATE SEQUENCE produccion.produccion_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4125 (class 0 OID 0)
-- Dependencies: 294
-- Name: produccion_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: neondb_owner
--

ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNED BY produccion.produccion_detalle.id;


--
-- TOC entry 295 (class 1259 OID 26312)
-- Name: registros_produccion; Type: TABLE; Schema: produccion; Owner: neondb_owner
--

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

--
-- TOC entry 4126 (class 0 OID 0)
-- Dependencies: 295
-- Name: COLUMN registros_produccion.horas; Type: COMMENT; Schema: produccion; Owner: neondb_owner
--

COMMENT ON COLUMN produccion.registros_produccion.horas IS 'Horas de trabajo empleadas en el registro de producción';


--
-- TOC entry 296 (class 1259 OID 26326)
-- Name: registros_produccion_id_seq; Type: SEQUENCE; Schema: produccion; Owner: neondb_owner
--

CREATE SEQUENCE produccion.registros_produccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.registros_produccion_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4127 (class 0 OID 0)
-- Dependencies: 296
-- Name: registros_produccion_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: neondb_owner
--

ALTER SEQUENCE produccion.registros_produccion_id_seq OWNED BY produccion.registros_produccion.id;


--
-- TOC entry 297 (class 1259 OID 26327)
-- Name: adelantos_sueldo; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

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

--
-- TOC entry 298 (class 1259 OID 26340)
-- Name: adelantos_sueldo_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.adelantos_sueldo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4128 (class 0 OID 0)
-- Dependencies: 298
-- Name: adelantos_sueldo_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNED BY rrhh.adelantos_sueldo.id;


--
-- TOC entry 299 (class 1259 OID 26341)
-- Name: cargos; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

CREATE TABLE rrhh.cargos (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    sueldo_referencial numeric(10,2)
);


ALTER TABLE rrhh.cargos OWNER TO neondb_owner;

--
-- TOC entry 300 (class 1259 OID 26346)
-- Name: cargos_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.cargos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.cargos_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4129 (class 0 OID 0)
-- Dependencies: 300
-- Name: cargos_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.cargos_id_seq OWNED BY rrhh.cargos.id;


--
-- TOC entry 301 (class 1259 OID 26347)
-- Name: conceptos_planilla; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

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

--
-- TOC entry 302 (class 1259 OID 26359)
-- Name: conceptos_planilla_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.conceptos_planilla_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4130 (class 0 OID 0)
-- Dependencies: 302
-- Name: conceptos_planilla_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNED BY rrhh.conceptos_planilla.id;


--
-- TOC entry 303 (class 1259 OID 26360)
-- Name: planilla_detalle; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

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

--
-- TOC entry 304 (class 1259 OID 26374)
-- Name: planilla_detalle_conceptos; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

CREATE TABLE rrhh.planilla_detalle_conceptos (
    id bigint NOT NULL,
    planilla_detalle_id bigint NOT NULL,
    concepto_id bigint NOT NULL,
    monto numeric(10,2) NOT NULL
);


ALTER TABLE rrhh.planilla_detalle_conceptos OWNER TO neondb_owner;

--
-- TOC entry 305 (class 1259 OID 26381)
-- Name: planilla_detalle_conceptos_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.planilla_detalle_conceptos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4131 (class 0 OID 0)
-- Dependencies: 305
-- Name: planilla_detalle_conceptos_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNED BY rrhh.planilla_detalle_conceptos.id;


--
-- TOC entry 306 (class 1259 OID 26382)
-- Name: planilla_detalle_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.planilla_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4132 (class 0 OID 0)
-- Dependencies: 306
-- Name: planilla_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNED BY rrhh.planilla_detalle.id;


--
-- TOC entry 307 (class 1259 OID 26383)
-- Name: planillas; Type: TABLE; Schema: rrhh; Owner: neondb_owner
--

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

--
-- TOC entry 308 (class 1259 OID 26402)
-- Name: planillas_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: neondb_owner
--

CREATE SEQUENCE rrhh.planillas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planillas_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4133 (class 0 OID 0)
-- Dependencies: 308
-- Name: planillas_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: neondb_owner
--

ALTER SEQUENCE rrhh.planillas_id_seq OWNED BY rrhh.planillas.id;


--
-- TOC entry 309 (class 1259 OID 26403)
-- Name: roles; Type: TABLE; Schema: seguridad; Owner: neondb_owner
--

CREATE TABLE seguridad.roles (
    id bigint NOT NULL,
    nombre character varying(50) NOT NULL,
    descripcion character varying(200)
);


ALTER TABLE seguridad.roles OWNER TO neondb_owner;

--
-- TOC entry 310 (class 1259 OID 26408)
-- Name: roles_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: neondb_owner
--

CREATE SEQUENCE seguridad.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.roles_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4134 (class 0 OID 0)
-- Dependencies: 310
-- Name: roles_id_seq; Type: SEQUENCE OWNED BY; Schema: seguridad; Owner: neondb_owner
--

ALTER SEQUENCE seguridad.roles_id_seq OWNED BY seguridad.roles.id;


--
-- TOC entry 311 (class 1259 OID 26409)
-- Name: usuarios; Type: TABLE; Schema: seguridad; Owner: neondb_owner
--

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

--
-- TOC entry 312 (class 1259 OID 26421)
-- Name: usuarios_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: neondb_owner
--

CREATE SEQUENCE seguridad.usuarios_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.usuarios_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4135 (class 0 OID 0)
-- Dependencies: 312
-- Name: usuarios_id_seq; Type: SEQUENCE OWNED BY; Schema: seguridad; Owner: neondb_owner
--

ALTER SEQUENCE seguridad.usuarios_id_seq OWNED BY seguridad.usuarios.id;


--
-- TOC entry 313 (class 1259 OID 26422)
-- Name: clientes; Type: TABLE; Schema: terceros; Owner: neondb_owner
--

CREATE TABLE terceros.clientes (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    codigo_cliente character varying(20),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.clientes OWNER TO neondb_owner;

--
-- TOC entry 314 (class 1259 OID 26429)
-- Name: clientes_id_seq; Type: SEQUENCE; Schema: terceros; Owner: neondb_owner
--

CREATE SEQUENCE terceros.clientes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.clientes_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4136 (class 0 OID 0)
-- Dependencies: 314
-- Name: clientes_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: neondb_owner
--

ALTER SEQUENCE terceros.clientes_id_seq OWNED BY terceros.clientes.id;


--
-- TOC entry 315 (class 1259 OID 26430)
-- Name: empleados; Type: TABLE; Schema: terceros; Owner: neondb_owner
--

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

--
-- TOC entry 316 (class 1259 OID 26440)
-- Name: empleados_id_seq; Type: SEQUENCE; Schema: terceros; Owner: neondb_owner
--

CREATE SEQUENCE terceros.empleados_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.empleados_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4137 (class 0 OID 0)
-- Dependencies: 316
-- Name: empleados_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: neondb_owner
--

ALTER SEQUENCE terceros.empleados_id_seq OWNED BY terceros.empleados.id;


--
-- TOC entry 317 (class 1259 OID 26441)
-- Name: personas; Type: TABLE; Schema: terceros; Owner: neondb_owner
--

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

--
-- TOC entry 318 (class 1259 OID 26452)
-- Name: personas_id_seq; Type: SEQUENCE; Schema: terceros; Owner: neondb_owner
--

CREATE SEQUENCE terceros.personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.personas_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4138 (class 0 OID 0)
-- Dependencies: 318
-- Name: personas_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: neondb_owner
--

ALTER SEQUENCE terceros.personas_id_seq OWNED BY terceros.personas.id;


--
-- TOC entry 319 (class 1259 OID 26454)
-- Name: proveedores; Type: TABLE; Schema: terceros; Owner: neondb_owner
--

CREATE TABLE terceros.proveedores (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    categoria character varying(50),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.proveedores OWNER TO neondb_owner;

--
-- TOC entry 320 (class 1259 OID 26461)
-- Name: proveedores_id_seq; Type: SEQUENCE; Schema: terceros; Owner: neondb_owner
--

CREATE SEQUENCE terceros.proveedores_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.proveedores_id_seq OWNER TO neondb_owner;

--
-- TOC entry 4139 (class 0 OID 0)
-- Dependencies: 320
-- Name: proveedores_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: neondb_owner
--

ALTER SEQUENCE terceros.proveedores_id_seq OWNED BY terceros.proveedores.id;


--
-- TOC entry 3511 (class 2604 OID 26462)
-- Name: compra_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.compra_detalle_id_seq'::regclass);


--
-- TOC entry 3512 (class 2604 OID 26463)
-- Name: compras id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras ALTER COLUMN id SET DEFAULT nextval('comercial.compras_id_seq'::regclass);


--
-- TOC entry 3520 (class 2604 OID 26464)
-- Name: devolucion_compra_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_compra_detalle_id_seq'::regclass);


--
-- TOC entry 3521 (class 2604 OID 26465)
-- Name: devolucion_venta_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_venta_detalle_id_seq'::regclass);


--
-- TOC entry 3522 (class 2604 OID 26466)
-- Name: devoluciones_compra id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_compra_id_seq'::regclass);


--
-- TOC entry 3528 (class 2604 OID 26467)
-- Name: devoluciones_venta id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_venta_id_seq'::regclass);


--
-- TOC entry 3534 (class 2604 OID 26468)
-- Name: venta_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.venta_detalle_id_seq'::regclass);


--
-- TOC entry 3535 (class 2604 OID 26469)
-- Name: ventas id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas ALTER COLUMN id SET DEFAULT nextval('comercial.ventas_id_seq'::regclass);


--
-- TOC entry 3544 (class 2604 OID 26470)
-- Name: registros_extraccion id; Type: DEFAULT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion ALTER COLUMN id SET DEFAULT nextval('extraccion.registros_extraccion_id_seq'::regclass);


--
-- TOC entry 3547 (class 2604 OID 26471)
-- Name: categorias_gasto id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto ALTER COLUMN id SET DEFAULT nextval('finanzas.categorias_gasto_id_seq'::regclass);


--
-- TOC entry 3548 (class 2604 OID 26472)
-- Name: cuentas_financieras id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_financieras_id_seq'::regclass);


--
-- TOC entry 3552 (class 2604 OID 26473)
-- Name: cuentas_por_cobrar id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_cobrar_id_seq'::regclass);


--
-- TOC entry 3557 (class 2604 OID 26474)
-- Name: cuentas_por_pagar id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_pagar_id_seq'::regclass);


--
-- TOC entry 3562 (class 2604 OID 26475)
-- Name: gasto_detalle id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle ALTER COLUMN id SET DEFAULT nextval('finanzas.gasto_detalle_id_seq'::regclass);


--
-- TOC entry 3564 (class 2604 OID 26476)
-- Name: gastos id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos ALTER COLUMN id SET DEFAULT nextval('finanzas.gastos_id_seq'::regclass);


--
-- TOC entry 3569 (class 2604 OID 26477)
-- Name: movimientos_caja_bancos id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos ALTER COLUMN id SET DEFAULT nextval('finanzas.movimientos_caja_bancos_id_seq'::regclass);


--
-- TOC entry 3572 (class 2604 OID 26478)
-- Name: almacenes id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes ALTER COLUMN id SET DEFAULT nextval('general.almacenes_id_seq'::regclass);


--
-- TOC entry 3575 (class 2604 OID 26479)
-- Name: canteras id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.canteras ALTER COLUMN id SET DEFAULT nextval('general.canteras_id_seq'::regclass);


--
-- TOC entry 3578 (class 2604 OID 26480)
-- Name: empresas id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas ALTER COLUMN id SET DEFAULT nextval('general.empresas_id_seq'::regclass);


--
-- TOC entry 3581 (class 2604 OID 26481)
-- Name: unidades_medida id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida ALTER COLUMN id SET DEFAULT nextval('general.unidades_medida_id_seq'::regclass);


--
-- TOC entry 3584 (class 2604 OID 26482)
-- Name: categorias_producto id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto ALTER COLUMN id SET DEFAULT nextval('inventario.categorias_producto_id_seq'::regclass);


--
-- TOC entry 3586 (class 2604 OID 26483)
-- Name: kardex_inventario id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.kardex_inventario_id_seq'::regclass);


--
-- TOC entry 3589 (class 2604 OID 26484)
-- Name: productos id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos ALTER COLUMN id SET DEFAULT nextval('inventario.productos_id_seq'::regclass);


--
-- TOC entry 3592 (class 2604 OID 26485)
-- Name: stock_almacen id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.stock_almacen_id_seq'::regclass);


--
-- TOC entry 3595 (class 2604 OID 26486)
-- Name: tipos_movimiento_inventario id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.tipos_movimiento_inventario_id_seq'::regclass);


--
-- TOC entry 3596 (class 2604 OID 26487)
-- Name: transferencia_detalle id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle ALTER COLUMN id SET DEFAULT nextval('inventario.transferencia_detalle_id_seq'::regclass);


--
-- TOC entry 3597 (class 2604 OID 26488)
-- Name: transferencias_almacen id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.transferencias_almacen_id_seq'::regclass);


--
-- TOC entry 3601 (class 2604 OID 26489)
-- Name: maquinas id; Type: DEFAULT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas ALTER COLUMN id SET DEFAULT nextval('maquinaria.maquinas_id_seq'::regclass);


--
-- TOC entry 3607 (class 2604 OID 26490)
-- Name: tipos_maquina id; Type: DEFAULT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina ALTER COLUMN id SET DEFAULT nextval('maquinaria.tipos_maquina_id_seq'::regclass);


--
-- TOC entry 3608 (class 2604 OID 26491)
-- Name: produccion_consumo id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_consumo_id_seq'::regclass);


--
-- TOC entry 3609 (class 2604 OID 26492)
-- Name: produccion_detalle id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_detalle_id_seq'::regclass);


--
-- TOC entry 3613 (class 2604 OID 26493)
-- Name: registros_produccion id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion ALTER COLUMN id SET DEFAULT nextval('produccion.registros_produccion_id_seq'::regclass);


--
-- TOC entry 3617 (class 2604 OID 26494)
-- Name: adelantos_sueldo id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo ALTER COLUMN id SET DEFAULT nextval('rrhh.adelantos_sueldo_id_seq'::regclass);


--
-- TOC entry 3621 (class 2604 OID 26495)
-- Name: cargos id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos ALTER COLUMN id SET DEFAULT nextval('rrhh.cargos_id_seq'::regclass);


--
-- TOC entry 3622 (class 2604 OID 26496)
-- Name: conceptos_planilla id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla ALTER COLUMN id SET DEFAULT nextval('rrhh.conceptos_planilla_id_seq'::regclass);


--
-- TOC entry 3625 (class 2604 OID 26497)
-- Name: planilla_detalle id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_id_seq'::regclass);


--
-- TOC entry 3630 (class 2604 OID 26498)
-- Name: planilla_detalle_conceptos id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_conceptos_id_seq'::regclass);


--
-- TOC entry 3631 (class 2604 OID 26499)
-- Name: planillas id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas ALTER COLUMN id SET DEFAULT nextval('rrhh.planillas_id_seq'::regclass);


--
-- TOC entry 3638 (class 2604 OID 26500)
-- Name: roles id; Type: DEFAULT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles ALTER COLUMN id SET DEFAULT nextval('seguridad.roles_id_seq'::regclass);


--
-- TOC entry 3639 (class 2604 OID 26501)
-- Name: usuarios id; Type: DEFAULT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios ALTER COLUMN id SET DEFAULT nextval('seguridad.usuarios_id_seq'::regclass);


--
-- TOC entry 3643 (class 2604 OID 26502)
-- Name: clientes id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes ALTER COLUMN id SET DEFAULT nextval('terceros.clientes_id_seq'::regclass);


--
-- TOC entry 3645 (class 2604 OID 26503)
-- Name: empleados id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados ALTER COLUMN id SET DEFAULT nextval('terceros.empleados_id_seq'::regclass);


--
-- TOC entry 3648 (class 2604 OID 26504)
-- Name: personas id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas ALTER COLUMN id SET DEFAULT nextval('terceros.personas_id_seq'::regclass);


--
-- TOC entry 3651 (class 2604 OID 26505)
-- Name: proveedores id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores ALTER COLUMN id SET DEFAULT nextval('terceros.proveedores_id_seq'::regclass);


--
-- TOC entry 3692 (class 2606 OID 26507)
-- Name: compra_detalle compra_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3694 (class 2606 OID 26509)
-- Name: compras compras_codigo_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_codigo_key UNIQUE (codigo);


--
-- TOC entry 3697 (class 2606 OID 26511)
-- Name: compras compras_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id);


--
-- TOC entry 3699 (class 2606 OID 26513)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_devolucion_compra_id_compra_detal_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_compra_detal_key UNIQUE (devolucion_compra_id, compra_detalle_id);


--
-- TOC entry 3702 (class 2606 OID 26515)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3704 (class 2606 OID 26517)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_linea_uk; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_linea_uk UNIQUE (devolucion_venta_id, venta_detalle_id);


--
-- TOC entry 3706 (class 2606 OID 26519)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3709 (class 2606 OID 26521)
-- Name: devoluciones_compra devoluciones_compra_codigo_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_codigo_key UNIQUE (codigo);


--
-- TOC entry 3712 (class 2606 OID 26523)
-- Name: devoluciones_compra devoluciones_compra_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_pkey PRIMARY KEY (id);


--
-- TOC entry 3715 (class 2606 OID 26525)
-- Name: devoluciones_venta devoluciones_venta_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_pkey PRIMARY KEY (id);


--
-- TOC entry 3718 (class 2606 OID 26527)
-- Name: venta_detalle venta_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3722 (class 2606 OID 26529)
-- Name: ventas ventas_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_pkey PRIMARY KEY (id);


--
-- TOC entry 3852 (class 2606 OID 40970)
-- Name: extraccion_detalle extraccion_detalle_pkey; Type: CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3854 (class 2606 OID 40972)
-- Name: extraccion_detalle extraccion_detalle_registro_producto_uk; Type: CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_registro_producto_uk UNIQUE (registro_id, producto_id);


--
-- TOC entry 3724 (class 2606 OID 26531)
-- Name: registros_extraccion registros_extraccion_pkey; Type: CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_pkey PRIMARY KEY (id);


--
-- TOC entry 3726 (class 2606 OID 26533)
-- Name: categorias_gasto categorias_gasto_nombre_key; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_nombre_key UNIQUE (nombre);


--
-- TOC entry 3728 (class 2606 OID 26535)
-- Name: categorias_gasto categorias_gasto_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_pkey PRIMARY KEY (id);


--
-- TOC entry 3730 (class 2606 OID 26537)
-- Name: cuentas_financieras cuentas_financieras_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_pkey PRIMARY KEY (id);


--
-- TOC entry 3732 (class 2606 OID 26539)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_pkey PRIMARY KEY (id);


--
-- TOC entry 3737 (class 2606 OID 26541)
-- Name: cuentas_por_pagar cuentas_por_pagar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_pkey PRIMARY KEY (id);


--
-- TOC entry 3739 (class 2606 OID 26543)
-- Name: gasto_detalle gasto_detalle_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3743 (class 2606 OID 26545)
-- Name: gastos gastos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_pkey PRIMARY KEY (id);


--
-- TOC entry 3748 (class 2606 OID 26547)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_pkey PRIMARY KEY (id);


--
-- TOC entry 3751 (class 2606 OID 26549)
-- Name: almacenes almacenes_codigo_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_codigo_key UNIQUE (codigo);


--
-- TOC entry 3753 (class 2606 OID 26551)
-- Name: almacenes almacenes_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_pkey PRIMARY KEY (id);


--
-- TOC entry 3755 (class 2606 OID 26553)
-- Name: canteras canteras_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.canteras
    ADD CONSTRAINT canteras_pkey PRIMARY KEY (id);


--
-- TOC entry 3757 (class 2606 OID 26555)
-- Name: empresas empresas_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_pkey PRIMARY KEY (id);


--
-- TOC entry 3759 (class 2606 OID 26557)
-- Name: empresas empresas_ruc_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_ruc_key UNIQUE (ruc);


--
-- TOC entry 3761 (class 2606 OID 26559)
-- Name: unidades_medida unidades_medida_codigo_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_codigo_key UNIQUE (codigo);


--
-- TOC entry 3763 (class 2606 OID 26561)
-- Name: unidades_medida unidades_medida_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_pkey PRIMARY KEY (id);


--
-- TOC entry 3765 (class 2606 OID 26563)
-- Name: ajuste_detalle ajuste_detalle_ajuste_producto_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_producto_key UNIQUE (ajuste_id, producto_id);


--
-- TOC entry 3767 (class 2606 OID 26565)
-- Name: ajuste_detalle ajuste_detalle_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3770 (class 2606 OID 26567)
-- Name: ajustes_inventario ajustes_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3772 (class 2606 OID 26569)
-- Name: categorias_producto categorias_producto_nombre_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_nombre_key UNIQUE (nombre);


--
-- TOC entry 3774 (class 2606 OID 26571)
-- Name: categorias_producto categorias_producto_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_pkey PRIMARY KEY (id);


--
-- TOC entry 3776 (class 2606 OID 26573)
-- Name: kardex_inventario kardex_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3778 (class 2606 OID 26575)
-- Name: productos productos_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_codigo_key UNIQUE (codigo);


--
-- TOC entry 3780 (class 2606 OID 26577)
-- Name: productos productos_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id);


--
-- TOC entry 3782 (class 2606 OID 26579)
-- Name: stock_almacen stock_almacen_almacen_id_producto_id_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_producto_id_key UNIQUE (almacen_id, producto_id);


--
-- TOC entry 3784 (class 2606 OID 26581)
-- Name: stock_almacen stock_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 3786 (class 2606 OID 26583)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_codigo_key UNIQUE (codigo);


--
-- TOC entry 3788 (class 2606 OID 26585)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3790 (class 2606 OID 26587)
-- Name: transferencia_detalle transferencia_detalle_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3792 (class 2606 OID 26589)
-- Name: transferencias_almacen transferencias_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 3794 (class 2606 OID 26591)
-- Name: maquinas maquinas_codigo_key; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_codigo_key UNIQUE (codigo);


--
-- TOC entry 3796 (class 2606 OID 26593)
-- Name: maquinas maquinas_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_pkey PRIMARY KEY (id);


--
-- TOC entry 3798 (class 2606 OID 26595)
-- Name: tipos_maquina tipos_maquina_nombre_key; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_nombre_key UNIQUE (nombre);


--
-- TOC entry 3800 (class 2606 OID 26597)
-- Name: tipos_maquina tipos_maquina_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_pkey PRIMARY KEY (id);


--
-- TOC entry 3802 (class 2606 OID 26599)
-- Name: produccion_consumo produccion_consumo_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_pkey PRIMARY KEY (id);


--
-- TOC entry 3804 (class 2606 OID 26601)
-- Name: produccion_detalle produccion_detalle_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3806 (class 2606 OID 26603)
-- Name: registros_produccion registros_produccion_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_pkey PRIMARY KEY (id);


--
-- TOC entry 3808 (class 2606 OID 26605)
-- Name: adelantos_sueldo adelantos_sueldo_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_pkey PRIMARY KEY (id);


--
-- TOC entry 3810 (class 2606 OID 26607)
-- Name: cargos cargos_nombre_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_nombre_key UNIQUE (nombre);


--
-- TOC entry 3812 (class 2606 OID 26609)
-- Name: cargos cargos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_pkey PRIMARY KEY (id);


--
-- TOC entry 3814 (class 2606 OID 26611)
-- Name: conceptos_planilla conceptos_planilla_codigo_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_codigo_key UNIQUE (codigo);


--
-- TOC entry 3816 (class 2606 OID 26613)
-- Name: conceptos_planilla conceptos_planilla_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_pkey PRIMARY KEY (id);


--
-- TOC entry 3820 (class 2606 OID 26615)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_pkey PRIMARY KEY (id);


--
-- TOC entry 3818 (class 2606 OID 26617)
-- Name: planilla_detalle planilla_detalle_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3822 (class 2606 OID 26619)
-- Name: planillas planillas_periodo_almacen_id_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_periodo_almacen_id_key UNIQUE (periodo, almacen_id);


--
-- TOC entry 3824 (class 2606 OID 26621)
-- Name: planillas planillas_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_pkey PRIMARY KEY (id);


--
-- TOC entry 3826 (class 2606 OID 26623)
-- Name: roles roles_nombre_key; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_nombre_key UNIQUE (nombre);


--
-- TOC entry 3828 (class 2606 OID 26625)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 3830 (class 2606 OID 26627)
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id);


--
-- TOC entry 3832 (class 2606 OID 26629)
-- Name: usuarios usuarios_username_key; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_username_key UNIQUE (username);


--
-- TOC entry 3834 (class 2606 OID 26631)
-- Name: clientes clientes_codigo_cliente_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_codigo_cliente_key UNIQUE (codigo_cliente);


--
-- TOC entry 3836 (class 2606 OID 26633)
-- Name: clientes clientes_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3838 (class 2606 OID 26635)
-- Name: clientes clientes_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id);


--
-- TOC entry 3840 (class 2606 OID 26637)
-- Name: empleados empleados_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3842 (class 2606 OID 26639)
-- Name: empleados empleados_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id);


--
-- TOC entry 3844 (class 2606 OID 26641)
-- Name: personas personas_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_pkey PRIMARY KEY (id);


--
-- TOC entry 3846 (class 2606 OID 26643)
-- Name: personas personas_tipo_documento_numero_documento_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_tipo_documento_numero_documento_key UNIQUE (tipo_documento, numero_documento);


--
-- TOC entry 3848 (class 2606 OID 26645)
-- Name: proveedores proveedores_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3850 (class 2606 OID 26647)
-- Name: proveedores proveedores_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id);


--
-- TOC entry 3695 (class 1259 OID 26648)
-- Name: compras_documento_proveedor_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX compras_documento_proveedor_uk ON comercial.compras USING btree (proveedor_id, tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3700 (class 1259 OID 26649)
-- Name: devolucion_compra_detalle_original_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devolucion_compra_detalle_original_idx ON comercial.devolucion_compra_detalle USING btree (compra_detalle_id);


--
-- TOC entry 3707 (class 1259 OID 26650)
-- Name: devolucion_venta_detalle_venta_detalle_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devolucion_venta_detalle_venta_detalle_idx ON comercial.devolucion_venta_detalle USING btree (venta_detalle_id);


--
-- TOC entry 3710 (class 1259 OID 26651)
-- Name: devoluciones_compra_compra_fecha_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devoluciones_compra_compra_fecha_idx ON comercial.devoluciones_compra USING btree (compra_id, fecha DESC, id DESC);


--
-- TOC entry 3713 (class 1259 OID 26652)
-- Name: devoluciones_venta_codigo_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX devoluciones_venta_codigo_uk ON comercial.devoluciones_venta USING btree (codigo);


--
-- TOC entry 3716 (class 1259 OID 26653)
-- Name: devoluciones_venta_venta_fecha_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devoluciones_venta_venta_fecha_idx ON comercial.devoluciones_venta USING btree (venta_id, fecha DESC, id DESC);


--
-- TOC entry 3719 (class 1259 OID 26654)
-- Name: ventas_codigo_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX ventas_codigo_uk ON comercial.ventas USING btree (codigo);


--
-- TOC entry 3720 (class 1259 OID 26655)
-- Name: ventas_documento_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX ventas_documento_uk ON comercial.ventas USING btree (tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3733 (class 1259 OID 26656)
-- Name: cuentas_por_cobrar_venta_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_cobrar_venta_uk ON finanzas.cuentas_por_cobrar USING btree (venta_id);


--
-- TOC entry 3734 (class 1259 OID 26657)
-- Name: cuentas_por_pagar_compra_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_pagar_compra_uk ON finanzas.cuentas_por_pagar USING btree (compra_id) WHERE (compra_id IS NOT NULL);


--
-- TOC entry 3735 (class 1259 OID 26658)
-- Name: cuentas_por_pagar_gasto_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_pagar_gasto_uk ON finanzas.cuentas_por_pagar USING btree (gasto_id) WHERE (gasto_id IS NOT NULL);


--
-- TOC entry 3740 (class 1259 OID 26659)
-- Name: gastos_codigo_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX gastos_codigo_uk ON finanzas.gastos USING btree (codigo);


--
-- TOC entry 3741 (class 1259 OID 26660)
-- Name: gastos_documento_proveedor_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX gastos_documento_proveedor_uk ON finanzas.gastos USING btree (COALESCE(proveedor_id, (0)::bigint), COALESCE(tipo_documento, ''::character varying), numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3744 (class 1259 OID 26661)
-- Name: movimientos_caja_bancos_almacen_fecha_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_almacen_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (almacen_id, fecha DESC, id DESC);


--
-- TOC entry 3745 (class 1259 OID 26662)
-- Name: movimientos_caja_bancos_cuenta_fecha_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_cuenta_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (cuenta_financiera_id, fecha DESC, id DESC);


--
-- TOC entry 3746 (class 1259 OID 26663)
-- Name: movimientos_caja_bancos_operacion_uuid_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_operacion_uuid_idx ON finanzas.movimientos_caja_bancos USING btree (operacion_uuid) WHERE (operacion_uuid IS NOT NULL);


--
-- TOC entry 3749 (class 1259 OID 26664)
-- Name: movimientos_caja_bancos_reversion_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX movimientos_caja_bancos_reversion_uk ON finanzas.movimientos_caja_bancos USING btree (movimiento_reversion_id) WHERE (movimiento_reversion_id IS NOT NULL);


--
-- TOC entry 3768 (class 1259 OID 26665)
-- Name: ajustes_inventario_fecha_idx; Type: INDEX; Schema: inventario; Owner: neondb_owner
--

CREATE INDEX ajustes_inventario_fecha_idx ON inventario.ajustes_inventario USING btree (fecha DESC);


--
-- TOC entry 3855 (class 2606 OID 26666)
-- Name: compra_detalle compra_detalle_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3856 (class 2606 OID 26671)
-- Name: compra_detalle compra_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3857 (class 2606 OID 26676)
-- Name: compras compras_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3858 (class 2606 OID 26681)
-- Name: compras compras_comprador_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_comprador_id_fkey FOREIGN KEY (comprador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3859 (class 2606 OID 26686)
-- Name: compras compras_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3860 (class 2606 OID 26691)
-- Name: compras compras_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3861 (class 2606 OID 26696)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_compra_detalle_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_compra_detalle_id_fkey FOREIGN KEY (compra_detalle_id) REFERENCES comercial.compra_detalle(id);


--
-- TOC entry 3862 (class 2606 OID 26701)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_devolucion_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_fkey FOREIGN KEY (devolucion_compra_id) REFERENCES comercial.devoluciones_compra(id);


--
-- TOC entry 3863 (class 2606 OID 26706)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3864 (class 2606 OID 26711)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_devolucion_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_devolucion_venta_id_fkey FOREIGN KEY (devolucion_venta_id) REFERENCES comercial.devoluciones_venta(id);


--
-- TOC entry 3865 (class 2606 OID 26716)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3866 (class 2606 OID 26721)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_venta_detalle_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_venta_detalle_id_fkey FOREIGN KEY (venta_detalle_id) REFERENCES comercial.venta_detalle(id);


--
-- TOC entry 3867 (class 2606 OID 26726)
-- Name: devoluciones_compra devoluciones_compra_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3868 (class 2606 OID 26731)
-- Name: devoluciones_compra devoluciones_compra_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3869 (class 2606 OID 26736)
-- Name: devoluciones_compra devoluciones_compra_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3870 (class 2606 OID 26741)
-- Name: devoluciones_compra devoluciones_compra_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3871 (class 2606 OID 26746)
-- Name: devoluciones_venta devoluciones_venta_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3872 (class 2606 OID 26751)
-- Name: devoluciones_venta devoluciones_venta_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3873 (class 2606 OID 26756)
-- Name: devoluciones_venta devoluciones_venta_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3874 (class 2606 OID 26761)
-- Name: devoluciones_venta devoluciones_venta_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3875 (class 2606 OID 26766)
-- Name: venta_detalle venta_detalle_maquinaria_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_maquinaria_id_fkey FOREIGN KEY (maquinaria_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 3876 (class 2606 OID 26771)
-- Name: venta_detalle venta_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3877 (class 2606 OID 26776)
-- Name: venta_detalle venta_detalle_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3878 (class 2606 OID 26781)
-- Name: ventas ventas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3879 (class 2606 OID 26786)
-- Name: ventas ventas_cliente_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES terceros.clientes(id);


--
-- TOC entry 3880 (class 2606 OID 26791)
-- Name: ventas ventas_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3881 (class 2606 OID 26796)
-- Name: ventas ventas_vendedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_vendedor_id_fkey FOREIGN KEY (vendedor_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3941 (class 2606 OID 40978)
-- Name: extraccion_detalle extraccion_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3942 (class 2606 OID 40973)
-- Name: extraccion_detalle extraccion_detalle_registro_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.extraccion_detalle
    ADD CONSTRAINT extraccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES extraccion.registros_extraccion(id);


--
-- TOC entry 3882 (class 2606 OID 26801)
-- Name: registros_extraccion registros_extraccion_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3883 (class 2606 OID 26806)
-- Name: registros_extraccion registros_extraccion_cantera_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_cantera_id_fkey FOREIGN KEY (cantera_id) REFERENCES general.canteras(id);


--
-- TOC entry 3884 (class 2606 OID 26811)
-- Name: registros_extraccion registros_extraccion_maquina_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_maquina_id_fkey FOREIGN KEY (maquina_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 3885 (class 2606 OID 26816)
-- Name: registros_extraccion registros_extraccion_operador_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_operador_id_fkey FOREIGN KEY (operador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3886 (class 2606 OID 26826)
-- Name: registros_extraccion registros_extraccion_usuario_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3887 (class 2606 OID 26831)
-- Name: cuentas_financieras cuentas_financieras_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3888 (class 2606 OID 26836)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_venta_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3889 (class 2606 OID 26841)
-- Name: cuentas_por_pagar cuentas_por_pagar_compra_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3890 (class 2606 OID 26846)
-- Name: cuentas_por_pagar cuentas_por_pagar_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 3891 (class 2606 OID 26851)
-- Name: cuentas_por_pagar cuentas_por_pagar_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3892 (class 2606 OID 26856)
-- Name: gasto_detalle gasto_detalle_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 3893 (class 2606 OID 26861)
-- Name: gastos gastos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3894 (class 2606 OID 26866)
-- Name: gastos gastos_categoria_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_categoria_gasto_id_fkey FOREIGN KEY (categoria_gasto_id) REFERENCES finanzas.categorias_gasto(id);


--
-- TOC entry 3895 (class 2606 OID 26871)
-- Name: gastos gastos_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3896 (class 2606 OID 26876)
-- Name: gastos gastos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3897 (class 2606 OID 26881)
-- Name: gastos gastos_usuario_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3898 (class 2606 OID 26886)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3899 (class 2606 OID 26891)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3900 (class 2606 OID 26896)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3901 (class 2606 OID 26901)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_reversion_fk; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_reversion_fk FOREIGN KEY (movimiento_reversion_id) REFERENCES finanzas.movimientos_caja_bancos(id);


--
-- TOC entry 3902 (class 2606 OID 26906)
-- Name: almacenes almacenes_empresa_id_fkey; Type: FK CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_empresa_id_fkey FOREIGN KEY (empresa_id) REFERENCES general.empresas(id);


--
-- TOC entry 3903 (class 2606 OID 26911)
-- Name: ajuste_detalle ajuste_detalle_ajuste_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_id_fkey FOREIGN KEY (ajuste_id) REFERENCES inventario.ajustes_inventario(id);


--
-- TOC entry 3904 (class 2606 OID 26916)
-- Name: ajuste_detalle ajuste_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3905 (class 2606 OID 26921)
-- Name: ajustes_inventario ajustes_inventario_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3906 (class 2606 OID 26926)
-- Name: ajustes_inventario ajustes_inventario_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3907 (class 2606 OID 26931)
-- Name: kardex_inventario kardex_inventario_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3908 (class 2606 OID 26936)
-- Name: kardex_inventario kardex_inventario_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3909 (class 2606 OID 26941)
-- Name: kardex_inventario kardex_inventario_tipo_movimiento_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_tipo_movimiento_id_fkey FOREIGN KEY (tipo_movimiento_id) REFERENCES inventario.tipos_movimiento_inventario(id);


--
-- TOC entry 3910 (class 2606 OID 26946)
-- Name: kardex_inventario kardex_inventario_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3911 (class 2606 OID 26951)
-- Name: productos productos_categoria_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES inventario.categorias_producto(id);


--
-- TOC entry 3912 (class 2606 OID 26956)
-- Name: productos productos_unidad_medida_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_unidad_medida_id_fkey FOREIGN KEY (unidad_medida_id) REFERENCES general.unidades_medida(id);


--
-- TOC entry 3913 (class 2606 OID 26961)
-- Name: stock_almacen stock_almacen_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3914 (class 2606 OID 26966)
-- Name: stock_almacen stock_almacen_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3915 (class 2606 OID 26971)
-- Name: transferencia_detalle transferencia_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3916 (class 2606 OID 26976)
-- Name: transferencia_detalle transferencia_detalle_transferencia_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_transferencia_id_fkey FOREIGN KEY (transferencia_id) REFERENCES inventario.transferencias_almacen(id);


--
-- TOC entry 3917 (class 2606 OID 26981)
-- Name: transferencias_almacen transferencias_almacen_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3918 (class 2606 OID 26986)
-- Name: transferencias_almacen transferencias_almacen_almacen_origen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_origen_id_fkey FOREIGN KEY (almacen_origen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3919 (class 2606 OID 26991)
-- Name: transferencias_almacen transferencias_almacen_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3920 (class 2606 OID 26996)
-- Name: maquinas maquinas_tipo_maquina_id_fkey; Type: FK CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_tipo_maquina_id_fkey FOREIGN KEY (tipo_maquina_id) REFERENCES maquinaria.tipos_maquina(id);


--
-- TOC entry 3921 (class 2606 OID 27001)
-- Name: produccion_consumo produccion_consumo_insumo_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_insumo_id_fkey FOREIGN KEY (insumo_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3922 (class 2606 OID 27006)
-- Name: produccion_consumo produccion_consumo_produccion_detalle_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_produccion_detalle_id_fkey FOREIGN KEY (produccion_detalle_id) REFERENCES produccion.produccion_detalle(id);


--
-- TOC entry 3923 (class 2606 OID 27011)
-- Name: produccion_detalle produccion_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3924 (class 2606 OID 27016)
-- Name: produccion_detalle produccion_detalle_registro_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES produccion.registros_produccion(id);


--
-- TOC entry 3925 (class 2606 OID 27021)
-- Name: registros_produccion registros_produccion_almacen_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3926 (class 2606 OID 27026)
-- Name: registros_produccion registros_produccion_responsable_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_responsable_id_fkey FOREIGN KEY (responsable_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3927 (class 2606 OID 27031)
-- Name: registros_produccion registros_produccion_usuario_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3928 (class 2606 OID 27036)
-- Name: adelantos_sueldo adelantos_sueldo_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3929 (class 2606 OID 27041)
-- Name: adelantos_sueldo adelantos_sueldo_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 3932 (class 2606 OID 27046)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_concepto_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_concepto_id_fkey FOREIGN KEY (concepto_id) REFERENCES rrhh.conceptos_planilla(id);


--
-- TOC entry 3933 (class 2606 OID 27051)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 3930 (class 2606 OID 27056)
-- Name: planilla_detalle planilla_detalle_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3931 (class 2606 OID 27061)
-- Name: planilla_detalle planilla_detalle_planilla_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_planilla_id_fkey FOREIGN KEY (planilla_id) REFERENCES rrhh.planillas(id);


--
-- TOC entry 3934 (class 2606 OID 27066)
-- Name: planillas planillas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3935 (class 2606 OID 27071)
-- Name: usuarios usuarios_empleado_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3936 (class 2606 OID 27076)
-- Name: usuarios usuarios_role_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_role_id_fkey FOREIGN KEY (role_id) REFERENCES seguridad.roles(id);


--
-- TOC entry 3937 (class 2606 OID 27081)
-- Name: clientes clientes_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 3938 (class 2606 OID 27086)
-- Name: empleados empleados_cargo_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_cargo_id_fkey FOREIGN KEY (cargo_id) REFERENCES rrhh.cargos(id);


--
-- TOC entry 3939 (class 2606 OID 27091)
-- Name: empleados empleados_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 3940 (class 2606 OID 27096)
-- Name: proveedores proveedores_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 2293 (class 826 OID 16399)
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: cloud_admin
--

ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON SEQUENCES TO neon_superuser WITH GRANT OPTION;


--
-- TOC entry 2292 (class 826 OID 16398)
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: cloud_admin
--

ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON TABLES TO neon_superuser WITH GRANT OPTION;


-- Completed on 2026-10-06 21:10:35

--
-- PostgreSQL database dump complete
--

\unrestrict ieokVgB4FpXNOW2clQJGMeKk1SPL18GIg0Ntf3OjnBHiYtNcec4ww6nin7jliNY

