--
-- PostgreSQL database dump
--

\restrict kuWpXwKPRfVtQAPv2Euk6RNFckjZRbZMpdlCuHLO42Jv6CfcDM49bJe6cVf1Dg4

-- Dumped from database version 18.6 (6569466)
-- Dumped by pg_dump version 18.4

-- Started on 2026-09-24 19:22:24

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
-- TOC entry 4176 (class 0 OID 0)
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
-- TOC entry 4177 (class 0 OID 0)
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
-- TOC entry 4178 (class 0 OID 0)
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
-- TOC entry 4179 (class 0 OID 0)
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
-- TOC entry 4180 (class 0 OID 0)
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
-- TOC entry 4181 (class 0 OID 0)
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
-- TOC entry 4182 (class 0 OID 0)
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
-- TOC entry 4183 (class 0 OID 0)
-- Dependencies: 244
-- Name: ventas_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: neondb_owner
--

ALTER SEQUENCE comercial.ventas_id_seq OWNED BY comercial.ventas.id;


--
-- TOC entry 245 (class 1259 OID 26006)
-- Name: registros_extraccion; Type: TABLE; Schema: extraccion; Owner: neondb_owner
--

CREATE TABLE extraccion.registros_extraccion (
    id bigint NOT NULL,
    cantera_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    almacen_destino_id bigint NOT NULL,
    operador_id bigint,
    maquina_id bigint,
    fecha date DEFAULT CURRENT_DATE NOT NULL,
    cantidad_extraida numeric(14,3) NOT NULL,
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
-- TOC entry 4184 (class 0 OID 0)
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
-- TOC entry 4185 (class 0 OID 0)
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
-- TOC entry 4186 (class 0 OID 0)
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
-- TOC entry 4187 (class 0 OID 0)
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
-- TOC entry 4188 (class 0 OID 0)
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
-- TOC entry 4189 (class 0 OID 0)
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
-- TOC entry 4190 (class 0 OID 0)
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
-- TOC entry 4191 (class 0 OID 0)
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
-- TOC entry 4192 (class 0 OID 0)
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
-- TOC entry 4193 (class 0 OID 0)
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
-- TOC entry 4194 (class 0 OID 0)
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
-- TOC entry 4195 (class 0 OID 0)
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
-- TOC entry 4196 (class 0 OID 0)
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
-- TOC entry 4197 (class 0 OID 0)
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
-- TOC entry 4198 (class 0 OID 0)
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
-- TOC entry 4199 (class 0 OID 0)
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
-- TOC entry 4200 (class 0 OID 0)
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
-- TOC entry 4201 (class 0 OID 0)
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
-- TOC entry 4202 (class 0 OID 0)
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
-- TOC entry 4203 (class 0 OID 0)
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
-- TOC entry 4204 (class 0 OID 0)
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
-- TOC entry 4205 (class 0 OID 0)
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
-- TOC entry 4206 (class 0 OID 0)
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
-- TOC entry 4207 (class 0 OID 0)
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
-- TOC entry 4208 (class 0 OID 0)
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
-- TOC entry 4209 (class 0 OID 0)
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
-- TOC entry 4210 (class 0 OID 0)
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
-- TOC entry 4211 (class 0 OID 0)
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
-- TOC entry 4212 (class 0 OID 0)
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
-- TOC entry 4213 (class 0 OID 0)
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
-- TOC entry 4214 (class 0 OID 0)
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
-- TOC entry 4215 (class 0 OID 0)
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
-- TOC entry 4216 (class 0 OID 0)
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
-- TOC entry 4217 (class 0 OID 0)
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
-- TOC entry 4218 (class 0 OID 0)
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
-- TOC entry 4219 (class 0 OID 0)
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
-- TOC entry 4220 (class 0 OID 0)
-- Dependencies: 320
-- Name: proveedores_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: neondb_owner
--

ALTER SEQUENCE terceros.proveedores_id_seq OWNED BY terceros.proveedores.id;


--
-- TOC entry 3506 (class 2604 OID 26462)
-- Name: compra_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.compra_detalle_id_seq'::regclass);


--
-- TOC entry 3507 (class 2604 OID 26463)
-- Name: compras id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras ALTER COLUMN id SET DEFAULT nextval('comercial.compras_id_seq'::regclass);


--
-- TOC entry 3515 (class 2604 OID 26464)
-- Name: devolucion_compra_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_compra_detalle_id_seq'::regclass);


--
-- TOC entry 3516 (class 2604 OID 26465)
-- Name: devolucion_venta_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.devolucion_venta_detalle_id_seq'::regclass);


--
-- TOC entry 3517 (class 2604 OID 26466)
-- Name: devoluciones_compra id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_compra_id_seq'::regclass);


--
-- TOC entry 3523 (class 2604 OID 26467)
-- Name: devoluciones_venta id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta ALTER COLUMN id SET DEFAULT nextval('comercial.devoluciones_venta_id_seq'::regclass);


--
-- TOC entry 3529 (class 2604 OID 26468)
-- Name: venta_detalle id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.venta_detalle_id_seq'::regclass);


--
-- TOC entry 3530 (class 2604 OID 26469)
-- Name: ventas id; Type: DEFAULT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas ALTER COLUMN id SET DEFAULT nextval('comercial.ventas_id_seq'::regclass);


--
-- TOC entry 3539 (class 2604 OID 26470)
-- Name: registros_extraccion id; Type: DEFAULT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion ALTER COLUMN id SET DEFAULT nextval('extraccion.registros_extraccion_id_seq'::regclass);


--
-- TOC entry 3542 (class 2604 OID 26471)
-- Name: categorias_gasto id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto ALTER COLUMN id SET DEFAULT nextval('finanzas.categorias_gasto_id_seq'::regclass);


--
-- TOC entry 3543 (class 2604 OID 26472)
-- Name: cuentas_financieras id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_financieras_id_seq'::regclass);


--
-- TOC entry 3547 (class 2604 OID 26473)
-- Name: cuentas_por_cobrar id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_cobrar_id_seq'::regclass);


--
-- TOC entry 3552 (class 2604 OID 26474)
-- Name: cuentas_por_pagar id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_pagar_id_seq'::regclass);


--
-- TOC entry 3557 (class 2604 OID 26475)
-- Name: gasto_detalle id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle ALTER COLUMN id SET DEFAULT nextval('finanzas.gasto_detalle_id_seq'::regclass);


--
-- TOC entry 3559 (class 2604 OID 26476)
-- Name: gastos id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos ALTER COLUMN id SET DEFAULT nextval('finanzas.gastos_id_seq'::regclass);


--
-- TOC entry 3564 (class 2604 OID 26477)
-- Name: movimientos_caja_bancos id; Type: DEFAULT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos ALTER COLUMN id SET DEFAULT nextval('finanzas.movimientos_caja_bancos_id_seq'::regclass);


--
-- TOC entry 3567 (class 2604 OID 26478)
-- Name: almacenes id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes ALTER COLUMN id SET DEFAULT nextval('general.almacenes_id_seq'::regclass);


--
-- TOC entry 3570 (class 2604 OID 26479)
-- Name: canteras id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.canteras ALTER COLUMN id SET DEFAULT nextval('general.canteras_id_seq'::regclass);


--
-- TOC entry 3573 (class 2604 OID 26480)
-- Name: empresas id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas ALTER COLUMN id SET DEFAULT nextval('general.empresas_id_seq'::regclass);


--
-- TOC entry 3576 (class 2604 OID 26481)
-- Name: unidades_medida id; Type: DEFAULT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida ALTER COLUMN id SET DEFAULT nextval('general.unidades_medida_id_seq'::regclass);


--
-- TOC entry 3579 (class 2604 OID 26482)
-- Name: categorias_producto id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto ALTER COLUMN id SET DEFAULT nextval('inventario.categorias_producto_id_seq'::regclass);


--
-- TOC entry 3581 (class 2604 OID 26483)
-- Name: kardex_inventario id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.kardex_inventario_id_seq'::regclass);


--
-- TOC entry 3584 (class 2604 OID 26484)
-- Name: productos id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos ALTER COLUMN id SET DEFAULT nextval('inventario.productos_id_seq'::regclass);


--
-- TOC entry 3587 (class 2604 OID 26485)
-- Name: stock_almacen id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.stock_almacen_id_seq'::regclass);


--
-- TOC entry 3590 (class 2604 OID 26486)
-- Name: tipos_movimiento_inventario id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.tipos_movimiento_inventario_id_seq'::regclass);


--
-- TOC entry 3591 (class 2604 OID 26487)
-- Name: transferencia_detalle id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle ALTER COLUMN id SET DEFAULT nextval('inventario.transferencia_detalle_id_seq'::regclass);


--
-- TOC entry 3592 (class 2604 OID 26488)
-- Name: transferencias_almacen id; Type: DEFAULT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.transferencias_almacen_id_seq'::regclass);


--
-- TOC entry 3596 (class 2604 OID 26489)
-- Name: maquinas id; Type: DEFAULT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas ALTER COLUMN id SET DEFAULT nextval('maquinaria.maquinas_id_seq'::regclass);


--
-- TOC entry 3602 (class 2604 OID 26490)
-- Name: tipos_maquina id; Type: DEFAULT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina ALTER COLUMN id SET DEFAULT nextval('maquinaria.tipos_maquina_id_seq'::regclass);


--
-- TOC entry 3603 (class 2604 OID 26491)
-- Name: produccion_consumo id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_consumo_id_seq'::regclass);


--
-- TOC entry 3604 (class 2604 OID 26492)
-- Name: produccion_detalle id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_detalle_id_seq'::regclass);


--
-- TOC entry 3608 (class 2604 OID 26493)
-- Name: registros_produccion id; Type: DEFAULT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion ALTER COLUMN id SET DEFAULT nextval('produccion.registros_produccion_id_seq'::regclass);


--
-- TOC entry 3612 (class 2604 OID 26494)
-- Name: adelantos_sueldo id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo ALTER COLUMN id SET DEFAULT nextval('rrhh.adelantos_sueldo_id_seq'::regclass);


--
-- TOC entry 3616 (class 2604 OID 26495)
-- Name: cargos id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos ALTER COLUMN id SET DEFAULT nextval('rrhh.cargos_id_seq'::regclass);


--
-- TOC entry 3617 (class 2604 OID 26496)
-- Name: conceptos_planilla id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla ALTER COLUMN id SET DEFAULT nextval('rrhh.conceptos_planilla_id_seq'::regclass);


--
-- TOC entry 3620 (class 2604 OID 26497)
-- Name: planilla_detalle id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_id_seq'::regclass);


--
-- TOC entry 3625 (class 2604 OID 26498)
-- Name: planilla_detalle_conceptos id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_conceptos_id_seq'::regclass);


--
-- TOC entry 3626 (class 2604 OID 26499)
-- Name: planillas id; Type: DEFAULT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas ALTER COLUMN id SET DEFAULT nextval('rrhh.planillas_id_seq'::regclass);


--
-- TOC entry 3633 (class 2604 OID 26500)
-- Name: roles id; Type: DEFAULT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles ALTER COLUMN id SET DEFAULT nextval('seguridad.roles_id_seq'::regclass);


--
-- TOC entry 3634 (class 2604 OID 26501)
-- Name: usuarios id; Type: DEFAULT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios ALTER COLUMN id SET DEFAULT nextval('seguridad.usuarios_id_seq'::regclass);


--
-- TOC entry 3638 (class 2604 OID 26502)
-- Name: clientes id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes ALTER COLUMN id SET DEFAULT nextval('terceros.clientes_id_seq'::regclass);


--
-- TOC entry 3640 (class 2604 OID 26503)
-- Name: empleados id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados ALTER COLUMN id SET DEFAULT nextval('terceros.empleados_id_seq'::regclass);


--
-- TOC entry 3643 (class 2604 OID 26504)
-- Name: personas id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas ALTER COLUMN id SET DEFAULT nextval('terceros.personas_id_seq'::regclass);


--
-- TOC entry 3646 (class 2604 OID 26505)
-- Name: proveedores id; Type: DEFAULT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores ALTER COLUMN id SET DEFAULT nextval('terceros.proveedores_id_seq'::regclass);


--
-- TOC entry 4079 (class 0 OID 25851)
-- Dependencies: 229
-- Data for Name: compra_detalle; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.compra_detalle (id, compra_id, producto_id, cantidad, costo_unitario, subtotal) FROM stdin;
1	1	1	12.000	88.0000	1056.00
\.


--
-- TOC entry 4081 (class 0 OID 25861)
-- Dependencies: 231
-- Data for Name: compras; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.compras (id, codigo, proveedor_id, almacen_destino_id, comprador_id, fecha, tipo_documento, serie_documento, numero_documento, forma_pago, subtotal, igv, total, estado, created_at, updated_at, usuario_id, observaciones) FROM stdin;
1	CMP-202608172221344816	1	1	1	2026-08-17	51245	99	99	contado	894.92	161.08	1056.00	recibida	2026-08-17 22:21:34.379533	2026-08-29 10:13:42.933869	2	\N
\.


--
-- TOC entry 4083 (class 0 OID 25889)
-- Dependencies: 233
-- Data for Name: devolucion_compra_detalle; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.devolucion_compra_detalle (id, devolucion_compra_id, compra_detalle_id, producto_id, cantidad, costo_unitario, subtotal) FROM stdin;
\.


--
-- TOC entry 4085 (class 0 OID 25903)
-- Dependencies: 235
-- Data for Name: devolucion_venta_detalle; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.devolucion_venta_detalle (id, devolucion_venta_id, venta_detalle_id, producto_id, cantidad, precio_unitario, subtotal) FROM stdin;
\.


--
-- TOC entry 4087 (class 0 OID 25917)
-- Dependencies: 237
-- Data for Name: devoluciones_compra; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.devoluciones_compra (id, codigo, compra_id, almacen_id, cuenta_financiera_id, usuario_id, fecha, motivo, monto_total, monto_aplicado_cxp, monto_reintegrado, estado, observaciones, created_at) FROM stdin;
\.


--
-- TOC entry 4089 (class 0 OID 25942)
-- Dependencies: 239
-- Data for Name: devoluciones_venta; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.devoluciones_venta (id, codigo, venta_id, almacen_id, cuenta_financiera_id, usuario_id, fecha, motivo, monto_total, monto_aplicado_cxc, monto_reembolsado, estado, observaciones, created_at) FROM stdin;
\.


--
-- TOC entry 4091 (class 0 OID 25969)
-- Dependencies: 241
-- Data for Name: venta_detalle; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.venta_detalle (id, venta_id, producto_id, maquinaria_id, alquiler_detalle_id, descripcion, cantidad, precio_unitario, subtotal) FROM stdin;
1	1	2	\N	\N	BLOQUE 12	10.000	150.00	1500.00
2	2	1	\N	\N	Arena Fina	1.000	54.00	54.00
5	5	2	\N	\N	BLOQUE 12	100.000	50.00	5000.00
16	11	4	\N	\N	Adoquin	3.000	23.00	69.00
17	11	1	\N	\N	Arena Fina	1.000	23.00	23.00
\.


--
-- TOC entry 4093 (class 0 OID 25975)
-- Dependencies: 243
-- Data for Name: ventas; Type: TABLE DATA; Schema: comercial; Owner: neondb_owner
--

COPY comercial.ventas (id, cliente_id, almacen_id, tipo_venta, fecha, forma_pago, moneda, subtotal, igv, total, estado, vendedor_id, observaciones, created_at, updated_at, codigo, tipo_documento, serie_documento, numero_documento, usuario_id) FROM stdin;
1	1	1	bloques	2026-08-18	contado	PEN	1271.19	228.81	1500.00	pendiente	1	dsd	2026-08-18 17:28:55.961875	2026-08-18 17:28:55.961875	VTA-202608181728553c57	60762855	92328	2323	2
2	1	1	agregados	2026-08-18	credito	PEN	45.76	8.24	54.00	confirmada	1	ff	2026-08-18 17:36:36.578003	2026-08-18 17:37:15.450034	VTA-20260818173636a16e	342	4334	david	2
5	2	1	bloques	2026-08-18	contado	PEN	4237.29	762.71	5000.00	confirmada	1	\N	2026-08-18 18:22:15.346568	2026-08-18 18:22:15.398599	VTA-20260818182215699f	\N	\N	\N	2
11	2	1	mixto	2026-08-18	contado	PEN	77.97	14.03	92.00	confirmada	1	\N	2026-08-18 20:34:58.619013	2026-08-18 20:34:58.649022	VTA-2026081820345894d8	342	2323	3232	2
\.


--
-- TOC entry 4095 (class 0 OID 26006)
-- Dependencies: 245
-- Data for Name: registros_extraccion; Type: TABLE DATA; Schema: extraccion; Owner: neondb_owner
--

COPY extraccion.registros_extraccion (id, cantera_id, producto_id, almacen_destino_id, operador_id, maquina_id, fecha, cantidad_extraida, observaciones, created_at, usuario_id) FROM stdin;
1	1	1	1	\N	\N	2026-08-17	10.000	test  de extraccion	2026-08-17 21:45:36.56662	2
\.


--
-- TOC entry 4097 (class 0 OID 26021)
-- Dependencies: 247
-- Data for Name: categorias_gasto; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.categorias_gasto (id, nombre, tipo) FROM stdin;
\.


--
-- TOC entry 4099 (class 0 OID 26028)
-- Dependencies: 249
-- Data for Name: cuentas_financieras; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.cuentas_financieras (id, tipo, nombre, almacen_id, banco, numero_cuenta, moneda, saldo_actual, activo) FROM stdin;
3	banco	yape cris	\N	\N	\N	PEN	4037.00	t
\.


--
-- TOC entry 4101 (class 0 OID 26042)
-- Dependencies: 251
-- Data for Name: cuentas_por_cobrar; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.cuentas_por_cobrar (id, venta_id, monto_total, monto_pagado, fecha_vencimiento, estado, created_at, updated_at) FROM stdin;
1	2	54.00	0.00	2026-08-18	vencido	2026-08-18 17:37:15.444988	2026-08-25 01:16:08.453304
\.


--
-- TOC entry 4103 (class 0 OID 26058)
-- Dependencies: 253
-- Data for Name: cuentas_por_pagar; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.cuentas_por_pagar (id, compra_id, gasto_id, proveedor_id, monto_total, monto_pagado, fecha_vencimiento, estado, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 4105 (class 0 OID 26074)
-- Dependencies: 255
-- Data for Name: gasto_detalle; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.gasto_detalle (id, gasto_id, descripcion, cantidad, monto) FROM stdin;
\.


--
-- TOC entry 4107 (class 0 OID 26082)
-- Dependencies: 257
-- Data for Name: gastos; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.gastos (id, categoria_gasto_id, registrado_por_id, proveedor_id, almacen_id, fecha, tipo_documento, numero_documento, monto_total, forma_pago, estado, observaciones, created_at, updated_at, codigo, usuario_id) FROM stdin;
\.


--
-- TOC entry 4109 (class 0 OID 26104)
-- Dependencies: 259
-- Data for Name: movimientos_caja_bancos; Type: TABLE DATA; Schema: finanzas; Owner: neondb_owner
--

COPY finanzas.movimientos_caja_bancos (id, cuenta_financiera_id, almacen_id, tipo_movimiento, concepto, monto, fecha, origen_tabla, origen_id, registrado_por_id, created_at, saldo_anterior, saldo_posterior, observaciones, operacion_uuid, movimiento_reversion_id) FROM stdin;
1	3	1	ingreso	Cobro de venta VTA-20260818182215699f	5000.00	2026-08-18	comercial.ventas	5	2	2026-08-18 18:22:15.367313	1.00	5001.00	\N	\N	\N
2	3	1	ingreso	Cobro de venta VTA-2026081820345894d8	92.00	2026-08-18	comercial.ventas	11	2	2026-08-18 20:34:58.640129	5001.00	5093.00	\N	\N	\N
3	3	1	egreso	Pago de compra CMP-202608172221344816	1056.00	2026-08-17	comercial.compras	1	2	2026-08-29 10:13:41.902989	5093.00	4037.00	\N	\N	\N
\.


--
-- TOC entry 4111 (class 0 OID 26120)
-- Dependencies: 261
-- Data for Name: almacenes; Type: TABLE DATA; Schema: general; Owner: neondb_owner
--

COPY general.almacenes (id, empresa_id, codigo, nombre, direccion, activo, created_at) FROM stdin;
1	1	VR	Villa Rica	Av. Puerto Bermudez 510	t	2026-08-17 19:17:25.77846
2	1	SL	San Luis	Marginal ruta 12	t	2026-08-17 19:17:55.328435
\.


--
-- TOC entry 4113 (class 0 OID 26132)
-- Dependencies: 263
-- Data for Name: canteras; Type: TABLE DATA; Schema: general; Owner: neondb_owner
--

COPY general.canteras (id, nombre, ubicacion, activo, created_at) FROM stdin;
1	Churumazu	La Merced	t	2026-08-17 19:18:57.888371
2	Rio bajo	San Ramon	t	2026-08-17 19:19:17.707191
\.


--
-- TOC entry 4115 (class 0 OID 26142)
-- Dependencies: 265
-- Data for Name: empresas; Type: TABLE DATA; Schema: general; Owner: neondb_owner
--

COPY general.empresas (id, ruc, razon_social, nombre_comercial, direccion_fiscal, telefono, email, activo, created_at) FROM stdin;
1	12345678941	BULCAR TECH SRL	Bulcar Tech	Av. Puerto Bermudez 790	919514239	utp@edu.com	t	2026-08-17 19:16:49.091013
\.


--
-- TOC entry 4117 (class 0 OID 26155)
-- Dependencies: 267
-- Data for Name: unidades_medida; Type: TABLE DATA; Schema: general; Owner: neondb_owner
--

COPY general.unidades_medida (id, codigo, nombre) FROM stdin;
1	UND	unidad
2	M3	metro cubico
\.


--
-- TOC entry 4119 (class 0 OID 26162)
-- Dependencies: 269
-- Data for Name: ajuste_detalle; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.ajuste_detalle (id, ajuste_id, producto_id, naturaleza, cantidad) FROM stdin;
\.


--
-- TOC entry 4121 (class 0 OID 26173)
-- Dependencies: 271
-- Data for Name: ajustes_inventario; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.ajustes_inventario (id, almacen_id, fecha, motivo, observaciones, usuario_id, created_at) FROM stdin;
\.


--
-- TOC entry 4123 (class 0 OID 26187)
-- Dependencies: 273
-- Data for Name: categorias_producto; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.categorias_producto (id, nombre, tipo, created_at) FROM stdin;
1	Cementos	materia_prima	2026-08-17 20:36:51.045819
2	Arenas para producción	materia_prima	2026-08-17 20:36:51.045819
3	Piedras para producción	materia_prima	2026-08-17 20:36:51.045819
4	Aditivos para concreto	materia_prima	2026-08-17 20:36:51.045819
5	Bloques de concreto	producto_terminado	2026-08-17 20:36:51.045819
6	Adoquines	producto_terminado	2026-08-17 20:36:51.045819
7	Sardineles	producto_terminado	2026-08-17 20:36:51.045819
8	Prefabricados de concreto	producto_terminado	2026-08-17 20:36:51.045819
9	Arenas	agregado	2026-08-17 20:36:51.045819
10	Piedra chancada	agregado	2026-08-17 20:36:51.045819
11	Hormigón	agregado	2026-08-17 20:36:51.045819
12	Materiales de embalaje	insumo	2026-08-17 20:36:51.045819
13	Herramientas y consumibles	insumo	2026-08-17 20:36:51.045819
14	Equipos de protección personal	insumo	2026-08-17 20:36:51.045819
15	Lubricantes	insumo	2026-08-17 20:36:51.045819
16	Filtros	repuesto	2026-08-17 20:36:51.045819
\.


--
-- TOC entry 4125 (class 0 OID 26196)
-- Dependencies: 275
-- Data for Name: kardex_inventario; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.kardex_inventario (id, almacen_id, producto_id, tipo_movimiento_id, fecha, cantidad, saldo_cantidad, documento_referencia, origen_tabla, origen_id, usuario_id, observaciones, created_at) FROM stdin;
1	1	1	5	2026-08-17 21:45:36.618333	10.000	10.000	EXT-000001	extraccion.registros_extraccion	1	2	test  de extraccion	2026-08-17 21:45:36.619373
3	1	1	7	2026-08-17 21:50:32.23214	5.000	5.000	PRO-000002	produccion.registros_produccion	2	2	test entrada produccion	2026-08-17 21:50:32.23214
4	1	2	6	2026-08-17 21:50:32.239998	100.000	100.000	PRO-000002	produccion.registros_produccion	2	2	test entrada produccion	2026-08-17 21:50:32.239998
5	1	1	12	2026-08-18 17:37:15.430123	1.000	4.000	VTA-20260818173636a16e	comercial.ventas	2	2	ff	2026-08-18 17:37:15.431126
6	1	2	12	2026-08-18 18:22:15.357769	100.000	0.000	VTA-20260818182215699f	comercial.ventas	5	2	\N	2026-08-18 18:22:15.3591
7	1	1	7	2026-08-18 20:32:54.896218	1.000	3.000	PRO-000003	produccion.registros_produccion	3	2	\N	2026-08-18 20:32:54.89722
8	1	4	6	2026-08-18 20:32:54.91345	100.000	100.000	PRO-000003	produccion.registros_produccion	3	2	\N	2026-08-18 20:32:54.91345
11	1	4	12	2026-08-18 20:34:58.627299	3.000	97.000	VTA-2026081820345894d8	comercial.ventas	11	2	\N	2026-08-18 20:34:58.627299
12	1	1	12	2026-08-18 20:34:58.633766	1.000	2.000	VTA-2026081820345894d8	comercial.ventas	11	2	\N	2026-08-18 20:34:58.633766
13	1	1	8	2026-08-29 10:13:42.763235	12.000	14.000	CMP-202608172221344816	comercial.compras	1	2	\N	2026-08-29 10:13:42.76557
\.


--
-- TOC entry 4127 (class 0 OID 26213)
-- Dependencies: 277
-- Data for Name: productos; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.productos (id, codigo, nombre, categoria_id, unidad_medida_id, activo, created_at) FROM stdin;
1	A01	Arena Fina	9	2	t	2026-08-17 20:26:48.235517
3	B-10	BLOQUE n10	5	1	t	2026-08-18 19:30:42.185252
2	B-12	BLOQUE n12	5	1	t	2026-08-17 20:39:17.340027
4	B-AD	Adoquin	5	1	t	2026-08-18 19:31:06.703746
\.


--
-- TOC entry 4129 (class 0 OID 26225)
-- Dependencies: 279
-- Data for Name: stock_almacen; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.stock_almacen (id, almacen_id, producto_id, cantidad, updated_at) FROM stdin;
2	1	2	0.000	2026-08-18 18:22:15.398599
3	1	4	97.000	2026-08-18 20:34:58.632262
1	1	1	14.000	2026-08-29 10:13:42.934868
\.


--
-- TOC entry 4131 (class 0 OID 26236)
-- Dependencies: 281
-- Data for Name: tipos_movimiento_inventario; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.tipos_movimiento_inventario (id, codigo, nombre, naturaleza) FROM stdin;
1	TRANSFERENCIA_SALIDA	Salida por transferencia	salida
2	TRANSFERENCIA_ENTRAD	Entrada por transferencia	entrada
3	AJUSTE_ENTRADA	Ajuste positivo de inventario	entrada
4	AJUSTE_SALIDA	Ajuste negativo de inventario	salida
5	EXTRACCION_ENTRADA	Entrada por extracción	entrada
6	PRODUCCION_ENTRADA	Entrada por producción	entrada
7	PRODUCCION_CONSUMO	Consumo de producción	salida
8	COMPRA_ENTRADA	Entrada por compra	entrada
12	VENTA_SALIDA	Salida por venta	salida
13	DEVOL_VENTA_ENTRAD	Entrada por devolución de venta	entrada
14	DEVOL_COMPRA_SALIDA	Salida por devolución de compra	salida
\.


--
-- TOC entry 4133 (class 0 OID 26245)
-- Dependencies: 283
-- Data for Name: transferencia_detalle; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.transferencia_detalle (id, transferencia_id, producto_id, cantidad) FROM stdin;
1	1	1	11.000
2	2	1	10.000
3	3	1	10.000
\.


--
-- TOC entry 4135 (class 0 OID 26253)
-- Dependencies: 285
-- Data for Name: transferencias_almacen; Type: TABLE DATA; Schema: inventario; Owner: neondb_owner
--

COPY inventario.transferencias_almacen (id, almacen_origen_id, almacen_destino_id, fecha, estado, usuario_id, observaciones, created_at) FROM stdin;
1	2	1	2026-08-17	anulada	2	test	2026-08-17 21:46:05.385037
2	2	1	2026-08-17	pendiente	2	\N	2026-08-17 21:46:42.336209
3	1	2	2026-08-17	pendiente	2	test	2026-08-17 21:47:43.629768
\.


--
-- TOC entry 4137 (class 0 OID 26269)
-- Dependencies: 287
-- Data for Name: maquinas; Type: TABLE DATA; Schema: maquinaria; Owner: neondb_owner
--

COPY maquinaria.maquinas (id, codigo, tipo_maquina_id, marca, modelo, anio_fabricacion, placa, numero_serie, horometro_actual, kilometraje_actual, estado, fecha_adquisicion, valor_adquisicion, activo, created_at) FROM stdin;
\.


--
-- TOC entry 4139 (class 0 OID 26285)
-- Dependencies: 289
-- Data for Name: tipos_maquina; Type: TABLE DATA; Schema: maquinaria; Owner: neondb_owner
--

COPY maquinaria.tipos_maquina (id, nombre) FROM stdin;
\.


--
-- TOC entry 4141 (class 0 OID 26291)
-- Dependencies: 291
-- Data for Name: produccion_consumo; Type: TABLE DATA; Schema: produccion; Owner: neondb_owner
--

COPY produccion.produccion_consumo (id, produccion_detalle_id, insumo_id, cantidad_consumida) FROM stdin;
2	2	1	5.0000
3	3	1	1.0000
\.


--
-- TOC entry 4143 (class 0 OID 26299)
-- Dependencies: 293
-- Data for Name: produccion_detalle; Type: TABLE DATA; Schema: produccion; Owner: neondb_owner
--

COPY produccion.produccion_detalle (id, registro_id, producto_id, cantidad_buena, cantidad_rechazada, motivo_rechazo, created_at) FROM stdin;
2	2	2	100	50	rotos	2026-08-17 21:50:32.226507
3	3	4	100	5	rotura	2026-08-18 20:32:54.863929
\.


--
-- TOC entry 4145 (class 0 OID 26312)
-- Dependencies: 295
-- Data for Name: registros_produccion; Type: TABLE DATA; Schema: produccion; Owner: neondb_owner
--

COPY produccion.registros_produccion (id, almacen_id, fecha, responsable_id, observaciones, created_at, updated_at, usuario_id, horas) FROM stdin;
2	1	2026-08-17	\N	test entrada produccion	2026-08-17 21:50:32.225455	2026-08-17 21:50:32.225455	2	0.00
3	1	2026-08-18	1	\N	2026-08-18 20:32:54.857088	2026-08-18 20:32:54.857088	2	0.00
\.


--
-- TOC entry 4147 (class 0 OID 26327)
-- Dependencies: 297
-- Data for Name: adelantos_sueldo; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.adelantos_sueldo (id, empleado_id, fecha, monto, motivo, estado, planilla_detalle_id, created_at) FROM stdin;
\.


--
-- TOC entry 4149 (class 0 OID 26341)
-- Dependencies: 299
-- Data for Name: cargos; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.cargos (id, nombre, sueldo_referencial) FROM stdin;
\.


--
-- TOC entry 4151 (class 0 OID 26347)
-- Dependencies: 301
-- Data for Name: conceptos_planilla; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.conceptos_planilla (id, codigo, nombre, tipo, afecta_essalud, afecta_renta) FROM stdin;
\.


--
-- TOC entry 4153 (class 0 OID 26360)
-- Dependencies: 303
-- Data for Name: planilla_detalle; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.planilla_detalle (id, planilla_id, empleado_id, sueldo_base, total_ingresos, total_descuentos, neto_pagar, dias_trabajados, created_at) FROM stdin;
\.


--
-- TOC entry 4154 (class 0 OID 26374)
-- Dependencies: 304
-- Data for Name: planilla_detalle_conceptos; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.planilla_detalle_conceptos (id, planilla_detalle_id, concepto_id, monto) FROM stdin;
\.


--
-- TOC entry 4157 (class 0 OID 26383)
-- Dependencies: 307
-- Data for Name: planillas; Type: TABLE DATA; Schema: rrhh; Owner: neondb_owner
--

COPY rrhh.planillas (id, periodo, fecha_pago, almacen_id, estado, total_ingresos, total_descuentos, total_neto, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 4159 (class 0 OID 26403)
-- Dependencies: 309
-- Data for Name: roles; Type: TABLE DATA; Schema: seguridad; Owner: neondb_owner
--

COPY seguridad.roles (id, nombre, descripcion) FROM stdin;
1	developer	todos los permisos
\.


--
-- TOC entry 4161 (class 0 OID 26409)
-- Dependencies: 311
-- Data for Name: usuarios; Type: TABLE DATA; Schema: seguridad; Owner: neondb_owner
--

COPY seguridad.usuarios (id, empleado_id, role_id, username, password_hash, email, activo, ultimo_acceso, created_at, updated_at) FROM stdin;
2	\N	1	admin	$2a$10$9YTItqdiklD8Fz3Sh.ey/uy1xePcOEZGGHrdsSHp6bv6poPOOOXsm	\N	t	2026-09-24 16:44:53.350474	2026-08-08 12:19:46.566431	2026-09-24 16:44:53.350474
\.


--
-- TOC entry 4163 (class 0 OID 26422)
-- Dependencies: 313
-- Data for Name: clientes; Type: TABLE DATA; Schema: terceros; Owner: neondb_owner
--

COPY terceros.clientes (id, persona_id, codigo_cliente, created_at) FROM stdin;
1	1	CLI-000001	2026-08-17 20:04:34.587766
2	4	CLI-000002	2026-08-18 18:21:13.079461
\.


--
-- TOC entry 4165 (class 0 OID 26430)
-- Dependencies: 315
-- Data for Name: empleados; Type: TABLE DATA; Schema: terceros; Owner: neondb_owner
--

COPY terceros.empleados (id, persona_id, cargo_id, fecha_ingreso, fecha_cese, tipo_contrato, sueldo_base, cuenta_bancaria, banco, activo, created_at) FROM stdin;
1	3	\N	\N	\N	\N	\N	\N	\N	t	2026-08-17 22:21:00.001584
\.


--
-- TOC entry 4167 (class 0 OID 26441)
-- Dependencies: 317
-- Data for Name: personas; Type: TABLE DATA; Schema: terceros; Owner: neondb_owner
--

COPY terceros.personas (id, tipo_documento, numero_documento, nombre_completo, razon_social, nombre_comercial, direccion, distrito, provincia, departamento, telefono, email, activo, created_at) FROM stdin;
1	DNI	60762855	CEMENTO ANDINO	CEMENTO ANDINO	ANDINO	Calle Las Moreras b32	Oxa	Villa Rica	Pasco	919541254	dhsjshd@utp.com	t	2026-08-17 20:04:34.547631
3	DNI	60762851	Luis Buleje	\N	\N	\N	\N	\N	\N	\N	\N	t	2026-08-17 22:20:35.114885
4	DNI	95857655	Carlos Ramirez	\N	\N	Calle Los Algarrobos	Santa anita	Lima	Lima	919514239	d4sh18@gmail.com	t	2026-08-18 18:21:13.065476
\.


--
-- TOC entry 4169 (class 0 OID 26454)
-- Dependencies: 319
-- Data for Name: proveedores; Type: TABLE DATA; Schema: terceros; Owner: neondb_owner
--

COPY terceros.proveedores (id, persona_id, categoria, created_at) FROM stdin;
1	1	CEMENTO	2026-08-17 20:17:13.796586
\.


--
-- TOC entry 4221 (class 0 OID 0)
-- Dependencies: 230
-- Name: compra_detalle_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.compra_detalle_id_seq', 1, true);


--
-- TOC entry 4222 (class 0 OID 0)
-- Dependencies: 232
-- Name: compras_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.compras_id_seq', 1, true);


--
-- TOC entry 4223 (class 0 OID 0)
-- Dependencies: 234
-- Name: devolucion_compra_detalle_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.devolucion_compra_detalle_id_seq', 1, true);


--
-- TOC entry 4224 (class 0 OID 0)
-- Dependencies: 236
-- Name: devolucion_venta_detalle_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.devolucion_venta_detalle_id_seq', 1, false);


--
-- TOC entry 4225 (class 0 OID 0)
-- Dependencies: 238
-- Name: devoluciones_compra_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.devoluciones_compra_id_seq', 1, true);


--
-- TOC entry 4226 (class 0 OID 0)
-- Dependencies: 240
-- Name: devoluciones_venta_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.devoluciones_venta_id_seq', 1, false);


--
-- TOC entry 4227 (class 0 OID 0)
-- Dependencies: 242
-- Name: venta_detalle_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.venta_detalle_id_seq', 17, true);


--
-- TOC entry 4228 (class 0 OID 0)
-- Dependencies: 244
-- Name: ventas_id_seq; Type: SEQUENCE SET; Schema: comercial; Owner: neondb_owner
--

SELECT pg_catalog.setval('comercial.ventas_id_seq', 11, true);


--
-- TOC entry 4229 (class 0 OID 0)
-- Dependencies: 246
-- Name: registros_extraccion_id_seq; Type: SEQUENCE SET; Schema: extraccion; Owner: neondb_owner
--

SELECT pg_catalog.setval('extraccion.registros_extraccion_id_seq', 1, true);


--
-- TOC entry 4230 (class 0 OID 0)
-- Dependencies: 248
-- Name: categorias_gasto_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.categorias_gasto_id_seq', 1, false);


--
-- TOC entry 4231 (class 0 OID 0)
-- Dependencies: 250
-- Name: cuentas_financieras_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.cuentas_financieras_id_seq', 3, true);


--
-- TOC entry 4232 (class 0 OID 0)
-- Dependencies: 252
-- Name: cuentas_por_cobrar_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.cuentas_por_cobrar_id_seq', 1, true);


--
-- TOC entry 4233 (class 0 OID 0)
-- Dependencies: 254
-- Name: cuentas_por_pagar_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.cuentas_por_pagar_id_seq', 1, false);


--
-- TOC entry 4234 (class 0 OID 0)
-- Dependencies: 256
-- Name: gasto_detalle_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.gasto_detalle_id_seq', 1, false);


--
-- TOC entry 4235 (class 0 OID 0)
-- Dependencies: 258
-- Name: gastos_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.gastos_id_seq', 1, false);


--
-- TOC entry 4236 (class 0 OID 0)
-- Dependencies: 260
-- Name: movimientos_caja_bancos_id_seq; Type: SEQUENCE SET; Schema: finanzas; Owner: neondb_owner
--

SELECT pg_catalog.setval('finanzas.movimientos_caja_bancos_id_seq', 3, true);


--
-- TOC entry 4237 (class 0 OID 0)
-- Dependencies: 262
-- Name: almacenes_id_seq; Type: SEQUENCE SET; Schema: general; Owner: neondb_owner
--

SELECT pg_catalog.setval('general.almacenes_id_seq', 2, true);


--
-- TOC entry 4238 (class 0 OID 0)
-- Dependencies: 264
-- Name: canteras_id_seq; Type: SEQUENCE SET; Schema: general; Owner: neondb_owner
--

SELECT pg_catalog.setval('general.canteras_id_seq', 2, true);


--
-- TOC entry 4239 (class 0 OID 0)
-- Dependencies: 266
-- Name: empresas_id_seq; Type: SEQUENCE SET; Schema: general; Owner: neondb_owner
--

SELECT pg_catalog.setval('general.empresas_id_seq', 1, true);


--
-- TOC entry 4240 (class 0 OID 0)
-- Dependencies: 268
-- Name: unidades_medida_id_seq; Type: SEQUENCE SET; Schema: general; Owner: neondb_owner
--

SELECT pg_catalog.setval('general.unidades_medida_id_seq', 2, true);


--
-- TOC entry 4241 (class 0 OID 0)
-- Dependencies: 270
-- Name: ajuste_detalle_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.ajuste_detalle_id_seq', 1, false);


--
-- TOC entry 4242 (class 0 OID 0)
-- Dependencies: 272
-- Name: ajustes_inventario_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.ajustes_inventario_id_seq', 1, false);


--
-- TOC entry 4243 (class 0 OID 0)
-- Dependencies: 274
-- Name: categorias_producto_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.categorias_producto_id_seq', 16, true);


--
-- TOC entry 4244 (class 0 OID 0)
-- Dependencies: 276
-- Name: kardex_inventario_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.kardex_inventario_id_seq', 13, true);


--
-- TOC entry 4245 (class 0 OID 0)
-- Dependencies: 278
-- Name: productos_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.productos_id_seq', 4, true);


--
-- TOC entry 4246 (class 0 OID 0)
-- Dependencies: 280
-- Name: stock_almacen_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.stock_almacen_id_seq', 3, true);


--
-- TOC entry 4247 (class 0 OID 0)
-- Dependencies: 282
-- Name: tipos_movimiento_inventario_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.tipos_movimiento_inventario_id_seq', 14, true);


--
-- TOC entry 4248 (class 0 OID 0)
-- Dependencies: 284
-- Name: transferencia_detalle_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.transferencia_detalle_id_seq', 3, true);


--
-- TOC entry 4249 (class 0 OID 0)
-- Dependencies: 286
-- Name: transferencias_almacen_id_seq; Type: SEQUENCE SET; Schema: inventario; Owner: neondb_owner
--

SELECT pg_catalog.setval('inventario.transferencias_almacen_id_seq', 3, true);


--
-- TOC entry 4250 (class 0 OID 0)
-- Dependencies: 288
-- Name: maquinas_id_seq; Type: SEQUENCE SET; Schema: maquinaria; Owner: neondb_owner
--

SELECT pg_catalog.setval('maquinaria.maquinas_id_seq', 1, false);


--
-- TOC entry 4251 (class 0 OID 0)
-- Dependencies: 290
-- Name: tipos_maquina_id_seq; Type: SEQUENCE SET; Schema: maquinaria; Owner: neondb_owner
--

SELECT pg_catalog.setval('maquinaria.tipos_maquina_id_seq', 1, false);


--
-- TOC entry 4252 (class 0 OID 0)
-- Dependencies: 292
-- Name: produccion_consumo_id_seq; Type: SEQUENCE SET; Schema: produccion; Owner: neondb_owner
--

SELECT pg_catalog.setval('produccion.produccion_consumo_id_seq', 3, true);


--
-- TOC entry 4253 (class 0 OID 0)
-- Dependencies: 294
-- Name: produccion_detalle_id_seq; Type: SEQUENCE SET; Schema: produccion; Owner: neondb_owner
--

SELECT pg_catalog.setval('produccion.produccion_detalle_id_seq', 3, true);


--
-- TOC entry 4254 (class 0 OID 0)
-- Dependencies: 296
-- Name: registros_produccion_id_seq; Type: SEQUENCE SET; Schema: produccion; Owner: neondb_owner
--

SELECT pg_catalog.setval('produccion.registros_produccion_id_seq', 3, true);


--
-- TOC entry 4255 (class 0 OID 0)
-- Dependencies: 298
-- Name: adelantos_sueldo_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.adelantos_sueldo_id_seq', 1, false);


--
-- TOC entry 4256 (class 0 OID 0)
-- Dependencies: 300
-- Name: cargos_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.cargos_id_seq', 1, false);


--
-- TOC entry 4257 (class 0 OID 0)
-- Dependencies: 302
-- Name: conceptos_planilla_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.conceptos_planilla_id_seq', 1, false);


--
-- TOC entry 4258 (class 0 OID 0)
-- Dependencies: 305
-- Name: planilla_detalle_conceptos_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.planilla_detalle_conceptos_id_seq', 1, false);


--
-- TOC entry 4259 (class 0 OID 0)
-- Dependencies: 306
-- Name: planilla_detalle_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.planilla_detalle_id_seq', 1, false);


--
-- TOC entry 4260 (class 0 OID 0)
-- Dependencies: 308
-- Name: planillas_id_seq; Type: SEQUENCE SET; Schema: rrhh; Owner: neondb_owner
--

SELECT pg_catalog.setval('rrhh.planillas_id_seq', 1, false);


--
-- TOC entry 4261 (class 0 OID 0)
-- Dependencies: 310
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: seguridad; Owner: neondb_owner
--

SELECT pg_catalog.setval('seguridad.roles_id_seq', 1, true);


--
-- TOC entry 4262 (class 0 OID 0)
-- Dependencies: 312
-- Name: usuarios_id_seq; Type: SEQUENCE SET; Schema: seguridad; Owner: neondb_owner
--

SELECT pg_catalog.setval('seguridad.usuarios_id_seq', 2, true);


--
-- TOC entry 4263 (class 0 OID 0)
-- Dependencies: 314
-- Name: clientes_id_seq; Type: SEQUENCE SET; Schema: terceros; Owner: neondb_owner
--

SELECT pg_catalog.setval('terceros.clientes_id_seq', 2, true);


--
-- TOC entry 4264 (class 0 OID 0)
-- Dependencies: 316
-- Name: empleados_id_seq; Type: SEQUENCE SET; Schema: terceros; Owner: neondb_owner
--

SELECT pg_catalog.setval('terceros.empleados_id_seq', 1, true);


--
-- TOC entry 4265 (class 0 OID 0)
-- Dependencies: 318
-- Name: personas_id_seq; Type: SEQUENCE SET; Schema: terceros; Owner: neondb_owner
--

SELECT pg_catalog.setval('terceros.personas_id_seq', 4, true);


--
-- TOC entry 4266 (class 0 OID 0)
-- Dependencies: 320
-- Name: proveedores_id_seq; Type: SEQUENCE SET; Schema: terceros; Owner: neondb_owner
--

SELECT pg_catalog.setval('terceros.proveedores_id_seq', 1, true);


--
-- TOC entry 3686 (class 2606 OID 26507)
-- Name: compra_detalle compra_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3688 (class 2606 OID 26509)
-- Name: compras compras_codigo_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_codigo_key UNIQUE (codigo);


--
-- TOC entry 3691 (class 2606 OID 26511)
-- Name: compras compras_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id);


--
-- TOC entry 3693 (class 2606 OID 26513)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_devolucion_compra_id_compra_detal_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_compra_detal_key UNIQUE (devolucion_compra_id, compra_detalle_id);


--
-- TOC entry 3696 (class 2606 OID 26515)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3698 (class 2606 OID 26517)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_linea_uk; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_linea_uk UNIQUE (devolucion_venta_id, venta_detalle_id);


--
-- TOC entry 3700 (class 2606 OID 26519)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3703 (class 2606 OID 26521)
-- Name: devoluciones_compra devoluciones_compra_codigo_key; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_codigo_key UNIQUE (codigo);


--
-- TOC entry 3706 (class 2606 OID 26523)
-- Name: devoluciones_compra devoluciones_compra_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_pkey PRIMARY KEY (id);


--
-- TOC entry 3709 (class 2606 OID 26525)
-- Name: devoluciones_venta devoluciones_venta_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_pkey PRIMARY KEY (id);


--
-- TOC entry 3712 (class 2606 OID 26527)
-- Name: venta_detalle venta_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3716 (class 2606 OID 26529)
-- Name: ventas ventas_pkey; Type: CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_pkey PRIMARY KEY (id);


--
-- TOC entry 3718 (class 2606 OID 26531)
-- Name: registros_extraccion registros_extraccion_pkey; Type: CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_pkey PRIMARY KEY (id);


--
-- TOC entry 3720 (class 2606 OID 26533)
-- Name: categorias_gasto categorias_gasto_nombre_key; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_nombre_key UNIQUE (nombre);


--
-- TOC entry 3722 (class 2606 OID 26535)
-- Name: categorias_gasto categorias_gasto_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_pkey PRIMARY KEY (id);


--
-- TOC entry 3724 (class 2606 OID 26537)
-- Name: cuentas_financieras cuentas_financieras_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_pkey PRIMARY KEY (id);


--
-- TOC entry 3726 (class 2606 OID 26539)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_pkey PRIMARY KEY (id);


--
-- TOC entry 3731 (class 2606 OID 26541)
-- Name: cuentas_por_pagar cuentas_por_pagar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_pkey PRIMARY KEY (id);


--
-- TOC entry 3733 (class 2606 OID 26543)
-- Name: gasto_detalle gasto_detalle_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3737 (class 2606 OID 26545)
-- Name: gastos gastos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_pkey PRIMARY KEY (id);


--
-- TOC entry 3742 (class 2606 OID 26547)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_pkey PRIMARY KEY (id);


--
-- TOC entry 3745 (class 2606 OID 26549)
-- Name: almacenes almacenes_codigo_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_codigo_key UNIQUE (codigo);


--
-- TOC entry 3747 (class 2606 OID 26551)
-- Name: almacenes almacenes_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_pkey PRIMARY KEY (id);


--
-- TOC entry 3749 (class 2606 OID 26553)
-- Name: canteras canteras_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.canteras
    ADD CONSTRAINT canteras_pkey PRIMARY KEY (id);


--
-- TOC entry 3751 (class 2606 OID 26555)
-- Name: empresas empresas_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_pkey PRIMARY KEY (id);


--
-- TOC entry 3753 (class 2606 OID 26557)
-- Name: empresas empresas_ruc_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_ruc_key UNIQUE (ruc);


--
-- TOC entry 3755 (class 2606 OID 26559)
-- Name: unidades_medida unidades_medida_codigo_key; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_codigo_key UNIQUE (codigo);


--
-- TOC entry 3757 (class 2606 OID 26561)
-- Name: unidades_medida unidades_medida_pkey; Type: CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_pkey PRIMARY KEY (id);


--
-- TOC entry 3759 (class 2606 OID 26563)
-- Name: ajuste_detalle ajuste_detalle_ajuste_producto_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_producto_key UNIQUE (ajuste_id, producto_id);


--
-- TOC entry 3761 (class 2606 OID 26565)
-- Name: ajuste_detalle ajuste_detalle_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3764 (class 2606 OID 26567)
-- Name: ajustes_inventario ajustes_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3766 (class 2606 OID 26569)
-- Name: categorias_producto categorias_producto_nombre_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_nombre_key UNIQUE (nombre);


--
-- TOC entry 3768 (class 2606 OID 26571)
-- Name: categorias_producto categorias_producto_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_pkey PRIMARY KEY (id);


--
-- TOC entry 3770 (class 2606 OID 26573)
-- Name: kardex_inventario kardex_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3772 (class 2606 OID 26575)
-- Name: productos productos_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_codigo_key UNIQUE (codigo);


--
-- TOC entry 3774 (class 2606 OID 26577)
-- Name: productos productos_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id);


--
-- TOC entry 3776 (class 2606 OID 26579)
-- Name: stock_almacen stock_almacen_almacen_id_producto_id_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_producto_id_key UNIQUE (almacen_id, producto_id);


--
-- TOC entry 3778 (class 2606 OID 26581)
-- Name: stock_almacen stock_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 3780 (class 2606 OID 26583)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_codigo_key UNIQUE (codigo);


--
-- TOC entry 3782 (class 2606 OID 26585)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 3784 (class 2606 OID 26587)
-- Name: transferencia_detalle transferencia_detalle_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3786 (class 2606 OID 26589)
-- Name: transferencias_almacen transferencias_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 3788 (class 2606 OID 26591)
-- Name: maquinas maquinas_codigo_key; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_codigo_key UNIQUE (codigo);


--
-- TOC entry 3790 (class 2606 OID 26593)
-- Name: maquinas maquinas_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_pkey PRIMARY KEY (id);


--
-- TOC entry 3792 (class 2606 OID 26595)
-- Name: tipos_maquina tipos_maquina_nombre_key; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_nombre_key UNIQUE (nombre);


--
-- TOC entry 3794 (class 2606 OID 26597)
-- Name: tipos_maquina tipos_maquina_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_pkey PRIMARY KEY (id);


--
-- TOC entry 3796 (class 2606 OID 26599)
-- Name: produccion_consumo produccion_consumo_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_pkey PRIMARY KEY (id);


--
-- TOC entry 3798 (class 2606 OID 26601)
-- Name: produccion_detalle produccion_detalle_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3800 (class 2606 OID 26603)
-- Name: registros_produccion registros_produccion_pkey; Type: CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_pkey PRIMARY KEY (id);


--
-- TOC entry 3802 (class 2606 OID 26605)
-- Name: adelantos_sueldo adelantos_sueldo_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_pkey PRIMARY KEY (id);


--
-- TOC entry 3804 (class 2606 OID 26607)
-- Name: cargos cargos_nombre_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_nombre_key UNIQUE (nombre);


--
-- TOC entry 3806 (class 2606 OID 26609)
-- Name: cargos cargos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_pkey PRIMARY KEY (id);


--
-- TOC entry 3808 (class 2606 OID 26611)
-- Name: conceptos_planilla conceptos_planilla_codigo_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_codigo_key UNIQUE (codigo);


--
-- TOC entry 3810 (class 2606 OID 26613)
-- Name: conceptos_planilla conceptos_planilla_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_pkey PRIMARY KEY (id);


--
-- TOC entry 3814 (class 2606 OID 26615)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_pkey PRIMARY KEY (id);


--
-- TOC entry 3812 (class 2606 OID 26617)
-- Name: planilla_detalle planilla_detalle_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 3816 (class 2606 OID 26619)
-- Name: planillas planillas_periodo_almacen_id_key; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_periodo_almacen_id_key UNIQUE (periodo, almacen_id);


--
-- TOC entry 3818 (class 2606 OID 26621)
-- Name: planillas planillas_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_pkey PRIMARY KEY (id);


--
-- TOC entry 3820 (class 2606 OID 26623)
-- Name: roles roles_nombre_key; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_nombre_key UNIQUE (nombre);


--
-- TOC entry 3822 (class 2606 OID 26625)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 3824 (class 2606 OID 26627)
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id);


--
-- TOC entry 3826 (class 2606 OID 26629)
-- Name: usuarios usuarios_username_key; Type: CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_username_key UNIQUE (username);


--
-- TOC entry 3828 (class 2606 OID 26631)
-- Name: clientes clientes_codigo_cliente_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_codigo_cliente_key UNIQUE (codigo_cliente);


--
-- TOC entry 3830 (class 2606 OID 26633)
-- Name: clientes clientes_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3832 (class 2606 OID 26635)
-- Name: clientes clientes_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id);


--
-- TOC entry 3834 (class 2606 OID 26637)
-- Name: empleados empleados_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3836 (class 2606 OID 26639)
-- Name: empleados empleados_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id);


--
-- TOC entry 3838 (class 2606 OID 26641)
-- Name: personas personas_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_pkey PRIMARY KEY (id);


--
-- TOC entry 3840 (class 2606 OID 26643)
-- Name: personas personas_tipo_documento_numero_documento_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_tipo_documento_numero_documento_key UNIQUE (tipo_documento, numero_documento);


--
-- TOC entry 3842 (class 2606 OID 26645)
-- Name: proveedores proveedores_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 3844 (class 2606 OID 26647)
-- Name: proveedores proveedores_pkey; Type: CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id);


--
-- TOC entry 3689 (class 1259 OID 26648)
-- Name: compras_documento_proveedor_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX compras_documento_proveedor_uk ON comercial.compras USING btree (proveedor_id, tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3694 (class 1259 OID 26649)
-- Name: devolucion_compra_detalle_original_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devolucion_compra_detalle_original_idx ON comercial.devolucion_compra_detalle USING btree (compra_detalle_id);


--
-- TOC entry 3701 (class 1259 OID 26650)
-- Name: devolucion_venta_detalle_venta_detalle_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devolucion_venta_detalle_venta_detalle_idx ON comercial.devolucion_venta_detalle USING btree (venta_detalle_id);


--
-- TOC entry 3704 (class 1259 OID 26651)
-- Name: devoluciones_compra_compra_fecha_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devoluciones_compra_compra_fecha_idx ON comercial.devoluciones_compra USING btree (compra_id, fecha DESC, id DESC);


--
-- TOC entry 3707 (class 1259 OID 26652)
-- Name: devoluciones_venta_codigo_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX devoluciones_venta_codigo_uk ON comercial.devoluciones_venta USING btree (codigo);


--
-- TOC entry 3710 (class 1259 OID 26653)
-- Name: devoluciones_venta_venta_fecha_idx; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE INDEX devoluciones_venta_venta_fecha_idx ON comercial.devoluciones_venta USING btree (venta_id, fecha DESC, id DESC);


--
-- TOC entry 3713 (class 1259 OID 26654)
-- Name: ventas_codigo_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX ventas_codigo_uk ON comercial.ventas USING btree (codigo);


--
-- TOC entry 3714 (class 1259 OID 26655)
-- Name: ventas_documento_uk; Type: INDEX; Schema: comercial; Owner: neondb_owner
--

CREATE UNIQUE INDEX ventas_documento_uk ON comercial.ventas USING btree (tipo_documento, serie_documento, numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3727 (class 1259 OID 26656)
-- Name: cuentas_por_cobrar_venta_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_cobrar_venta_uk ON finanzas.cuentas_por_cobrar USING btree (venta_id);


--
-- TOC entry 3728 (class 1259 OID 26657)
-- Name: cuentas_por_pagar_compra_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_pagar_compra_uk ON finanzas.cuentas_por_pagar USING btree (compra_id) WHERE (compra_id IS NOT NULL);


--
-- TOC entry 3729 (class 1259 OID 26658)
-- Name: cuentas_por_pagar_gasto_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX cuentas_por_pagar_gasto_uk ON finanzas.cuentas_por_pagar USING btree (gasto_id) WHERE (gasto_id IS NOT NULL);


--
-- TOC entry 3734 (class 1259 OID 26659)
-- Name: gastos_codigo_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX gastos_codigo_uk ON finanzas.gastos USING btree (codigo);


--
-- TOC entry 3735 (class 1259 OID 26660)
-- Name: gastos_documento_proveedor_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX gastos_documento_proveedor_uk ON finanzas.gastos USING btree (COALESCE(proveedor_id, (0)::bigint), COALESCE(tipo_documento, ''::character varying), numero_documento) WHERE (numero_documento IS NOT NULL);


--
-- TOC entry 3738 (class 1259 OID 26661)
-- Name: movimientos_caja_bancos_almacen_fecha_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_almacen_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (almacen_id, fecha DESC, id DESC);


--
-- TOC entry 3739 (class 1259 OID 26662)
-- Name: movimientos_caja_bancos_cuenta_fecha_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_cuenta_fecha_idx ON finanzas.movimientos_caja_bancos USING btree (cuenta_financiera_id, fecha DESC, id DESC);


--
-- TOC entry 3740 (class 1259 OID 26663)
-- Name: movimientos_caja_bancos_operacion_uuid_idx; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE INDEX movimientos_caja_bancos_operacion_uuid_idx ON finanzas.movimientos_caja_bancos USING btree (operacion_uuid) WHERE (operacion_uuid IS NOT NULL);


--
-- TOC entry 3743 (class 1259 OID 26664)
-- Name: movimientos_caja_bancos_reversion_uk; Type: INDEX; Schema: finanzas; Owner: neondb_owner
--

CREATE UNIQUE INDEX movimientos_caja_bancos_reversion_uk ON finanzas.movimientos_caja_bancos USING btree (movimiento_reversion_id) WHERE (movimiento_reversion_id IS NOT NULL);


--
-- TOC entry 3762 (class 1259 OID 26665)
-- Name: ajustes_inventario_fecha_idx; Type: INDEX; Schema: inventario; Owner: neondb_owner
--

CREATE INDEX ajustes_inventario_fecha_idx ON inventario.ajustes_inventario USING btree (fecha DESC);


--
-- TOC entry 3845 (class 2606 OID 26666)
-- Name: compra_detalle compra_detalle_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3846 (class 2606 OID 26671)
-- Name: compra_detalle compra_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3847 (class 2606 OID 26676)
-- Name: compras compras_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3848 (class 2606 OID 26681)
-- Name: compras compras_comprador_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_comprador_id_fkey FOREIGN KEY (comprador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3849 (class 2606 OID 26686)
-- Name: compras compras_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3850 (class 2606 OID 26691)
-- Name: compras compras_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3851 (class 2606 OID 26696)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_compra_detalle_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_compra_detalle_id_fkey FOREIGN KEY (compra_detalle_id) REFERENCES comercial.compra_detalle(id);


--
-- TOC entry 3852 (class 2606 OID 26701)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_devolucion_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_devolucion_compra_id_fkey FOREIGN KEY (devolucion_compra_id) REFERENCES comercial.devoluciones_compra(id);


--
-- TOC entry 3853 (class 2606 OID 26706)
-- Name: devolucion_compra_detalle devolucion_compra_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_compra_detalle
    ADD CONSTRAINT devolucion_compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3854 (class 2606 OID 26711)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_devolucion_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_devolucion_venta_id_fkey FOREIGN KEY (devolucion_venta_id) REFERENCES comercial.devoluciones_venta(id);


--
-- TOC entry 3855 (class 2606 OID 26716)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3856 (class 2606 OID 26721)
-- Name: devolucion_venta_detalle devolucion_venta_detalle_venta_detalle_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devolucion_venta_detalle
    ADD CONSTRAINT devolucion_venta_detalle_venta_detalle_id_fkey FOREIGN KEY (venta_detalle_id) REFERENCES comercial.venta_detalle(id);


--
-- TOC entry 3857 (class 2606 OID 26726)
-- Name: devoluciones_compra devoluciones_compra_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3858 (class 2606 OID 26731)
-- Name: devoluciones_compra devoluciones_compra_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3859 (class 2606 OID 26736)
-- Name: devoluciones_compra devoluciones_compra_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3860 (class 2606 OID 26741)
-- Name: devoluciones_compra devoluciones_compra_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_compra
    ADD CONSTRAINT devoluciones_compra_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3861 (class 2606 OID 26746)
-- Name: devoluciones_venta devoluciones_venta_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3862 (class 2606 OID 26751)
-- Name: devoluciones_venta devoluciones_venta_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3863 (class 2606 OID 26756)
-- Name: devoluciones_venta devoluciones_venta_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3864 (class 2606 OID 26761)
-- Name: devoluciones_venta devoluciones_venta_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.devoluciones_venta
    ADD CONSTRAINT devoluciones_venta_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3865 (class 2606 OID 26766)
-- Name: venta_detalle venta_detalle_maquinaria_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_maquinaria_id_fkey FOREIGN KEY (maquinaria_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 3866 (class 2606 OID 26771)
-- Name: venta_detalle venta_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3867 (class 2606 OID 26776)
-- Name: venta_detalle venta_detalle_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3868 (class 2606 OID 26781)
-- Name: ventas ventas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3869 (class 2606 OID 26786)
-- Name: ventas ventas_cliente_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES terceros.clientes(id);


--
-- TOC entry 3870 (class 2606 OID 26791)
-- Name: ventas ventas_usuario_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3871 (class 2606 OID 26796)
-- Name: ventas ventas_vendedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: neondb_owner
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_vendedor_id_fkey FOREIGN KEY (vendedor_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3872 (class 2606 OID 26801)
-- Name: registros_extraccion registros_extraccion_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3873 (class 2606 OID 26806)
-- Name: registros_extraccion registros_extraccion_cantera_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_cantera_id_fkey FOREIGN KEY (cantera_id) REFERENCES general.canteras(id);


--
-- TOC entry 3874 (class 2606 OID 26811)
-- Name: registros_extraccion registros_extraccion_maquina_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_maquina_id_fkey FOREIGN KEY (maquina_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 3875 (class 2606 OID 26816)
-- Name: registros_extraccion registros_extraccion_operador_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_operador_id_fkey FOREIGN KEY (operador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3876 (class 2606 OID 26821)
-- Name: registros_extraccion registros_extraccion_producto_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3877 (class 2606 OID 26826)
-- Name: registros_extraccion registros_extraccion_usuario_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: neondb_owner
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3878 (class 2606 OID 26831)
-- Name: cuentas_financieras cuentas_financieras_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3879 (class 2606 OID 26836)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_venta_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 3880 (class 2606 OID 26841)
-- Name: cuentas_por_pagar cuentas_por_pagar_compra_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 3881 (class 2606 OID 26846)
-- Name: cuentas_por_pagar cuentas_por_pagar_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 3882 (class 2606 OID 26851)
-- Name: cuentas_por_pagar cuentas_por_pagar_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3883 (class 2606 OID 26856)
-- Name: gasto_detalle gasto_detalle_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 3884 (class 2606 OID 26861)
-- Name: gastos gastos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3885 (class 2606 OID 26866)
-- Name: gastos gastos_categoria_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_categoria_gasto_id_fkey FOREIGN KEY (categoria_gasto_id) REFERENCES finanzas.categorias_gasto(id);


--
-- TOC entry 3886 (class 2606 OID 26871)
-- Name: gastos gastos_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 3887 (class 2606 OID 26876)
-- Name: gastos gastos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3888 (class 2606 OID 26881)
-- Name: gastos gastos_usuario_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3889 (class 2606 OID 26886)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3890 (class 2606 OID 26891)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 3891 (class 2606 OID 26896)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3892 (class 2606 OID 26901)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_reversion_fk; Type: FK CONSTRAINT; Schema: finanzas; Owner: neondb_owner
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_reversion_fk FOREIGN KEY (movimiento_reversion_id) REFERENCES finanzas.movimientos_caja_bancos(id);


--
-- TOC entry 3893 (class 2606 OID 26906)
-- Name: almacenes almacenes_empresa_id_fkey; Type: FK CONSTRAINT; Schema: general; Owner: neondb_owner
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_empresa_id_fkey FOREIGN KEY (empresa_id) REFERENCES general.empresas(id);


--
-- TOC entry 3894 (class 2606 OID 26911)
-- Name: ajuste_detalle ajuste_detalle_ajuste_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_ajuste_id_fkey FOREIGN KEY (ajuste_id) REFERENCES inventario.ajustes_inventario(id);


--
-- TOC entry 3895 (class 2606 OID 26916)
-- Name: ajuste_detalle ajuste_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajuste_detalle
    ADD CONSTRAINT ajuste_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3896 (class 2606 OID 26921)
-- Name: ajustes_inventario ajustes_inventario_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3897 (class 2606 OID 26926)
-- Name: ajustes_inventario ajustes_inventario_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.ajustes_inventario
    ADD CONSTRAINT ajustes_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3898 (class 2606 OID 26931)
-- Name: kardex_inventario kardex_inventario_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3899 (class 2606 OID 26936)
-- Name: kardex_inventario kardex_inventario_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3900 (class 2606 OID 26941)
-- Name: kardex_inventario kardex_inventario_tipo_movimiento_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_tipo_movimiento_id_fkey FOREIGN KEY (tipo_movimiento_id) REFERENCES inventario.tipos_movimiento_inventario(id);


--
-- TOC entry 3901 (class 2606 OID 26946)
-- Name: kardex_inventario kardex_inventario_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3902 (class 2606 OID 26951)
-- Name: productos productos_categoria_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES inventario.categorias_producto(id);


--
-- TOC entry 3903 (class 2606 OID 26956)
-- Name: productos productos_unidad_medida_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_unidad_medida_id_fkey FOREIGN KEY (unidad_medida_id) REFERENCES general.unidades_medida(id);


--
-- TOC entry 3904 (class 2606 OID 26961)
-- Name: stock_almacen stock_almacen_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3905 (class 2606 OID 26966)
-- Name: stock_almacen stock_almacen_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3906 (class 2606 OID 26971)
-- Name: transferencia_detalle transferencia_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3907 (class 2606 OID 26976)
-- Name: transferencia_detalle transferencia_detalle_transferencia_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_transferencia_id_fkey FOREIGN KEY (transferencia_id) REFERENCES inventario.transferencias_almacen(id);


--
-- TOC entry 3908 (class 2606 OID 26981)
-- Name: transferencias_almacen transferencias_almacen_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3909 (class 2606 OID 26986)
-- Name: transferencias_almacen transferencias_almacen_almacen_origen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_origen_id_fkey FOREIGN KEY (almacen_origen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3910 (class 2606 OID 26991)
-- Name: transferencias_almacen transferencias_almacen_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: neondb_owner
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3911 (class 2606 OID 26996)
-- Name: maquinas maquinas_tipo_maquina_id_fkey; Type: FK CONSTRAINT; Schema: maquinaria; Owner: neondb_owner
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_tipo_maquina_id_fkey FOREIGN KEY (tipo_maquina_id) REFERENCES maquinaria.tipos_maquina(id);


--
-- TOC entry 3912 (class 2606 OID 27001)
-- Name: produccion_consumo produccion_consumo_insumo_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_insumo_id_fkey FOREIGN KEY (insumo_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3913 (class 2606 OID 27006)
-- Name: produccion_consumo produccion_consumo_produccion_detalle_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_produccion_detalle_id_fkey FOREIGN KEY (produccion_detalle_id) REFERENCES produccion.produccion_detalle(id);


--
-- TOC entry 3914 (class 2606 OID 27011)
-- Name: produccion_detalle produccion_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 3915 (class 2606 OID 27016)
-- Name: produccion_detalle produccion_detalle_registro_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES produccion.registros_produccion(id);


--
-- TOC entry 3916 (class 2606 OID 27021)
-- Name: registros_produccion registros_produccion_almacen_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3917 (class 2606 OID 27026)
-- Name: registros_produccion registros_produccion_responsable_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_responsable_id_fkey FOREIGN KEY (responsable_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3918 (class 2606 OID 27031)
-- Name: registros_produccion registros_produccion_usuario_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: neondb_owner
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 3919 (class 2606 OID 27036)
-- Name: adelantos_sueldo adelantos_sueldo_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3920 (class 2606 OID 27041)
-- Name: adelantos_sueldo adelantos_sueldo_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 3923 (class 2606 OID 27046)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_concepto_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_concepto_id_fkey FOREIGN KEY (concepto_id) REFERENCES rrhh.conceptos_planilla(id);


--
-- TOC entry 3924 (class 2606 OID 27051)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 3921 (class 2606 OID 27056)
-- Name: planilla_detalle planilla_detalle_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3922 (class 2606 OID 27061)
-- Name: planilla_detalle planilla_detalle_planilla_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_planilla_id_fkey FOREIGN KEY (planilla_id) REFERENCES rrhh.planillas(id);


--
-- TOC entry 3925 (class 2606 OID 27066)
-- Name: planillas planillas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: neondb_owner
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 3926 (class 2606 OID 27071)
-- Name: usuarios usuarios_empleado_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 3927 (class 2606 OID 27076)
-- Name: usuarios usuarios_role_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: neondb_owner
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_role_id_fkey FOREIGN KEY (role_id) REFERENCES seguridad.roles(id);


--
-- TOC entry 3928 (class 2606 OID 27081)
-- Name: clientes clientes_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 3929 (class 2606 OID 27086)
-- Name: empleados empleados_cargo_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_cargo_id_fkey FOREIGN KEY (cargo_id) REFERENCES rrhh.cargos(id);


--
-- TOC entry 3930 (class 2606 OID 27091)
-- Name: empleados empleados_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 3931 (class 2606 OID 27096)
-- Name: proveedores proveedores_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: neondb_owner
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 2288 (class 826 OID 16399)
-- Name: DEFAULT PRIVILEGES FOR SEQUENCES; Type: DEFAULT ACL; Schema: public; Owner: cloud_admin
--

ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON SEQUENCES TO neon_superuser WITH GRANT OPTION;


--
-- TOC entry 2287 (class 826 OID 16398)
-- Name: DEFAULT PRIVILEGES FOR TABLES; Type: DEFAULT ACL; Schema: public; Owner: cloud_admin
--

ALTER DEFAULT PRIVILEGES FOR ROLE cloud_admin IN SCHEMA public GRANT ALL ON TABLES TO neon_superuser WITH GRANT OPTION;


-- Completed on 2026-09-24 19:22:41

--
-- PostgreSQL database dump complete
--

\unrestrict kuWpXwKPRfVtQAPv2Euk6RNFckjZRbZMpdlCuHLO42Jv6CfcDM49bJe6cVf1Dg4

