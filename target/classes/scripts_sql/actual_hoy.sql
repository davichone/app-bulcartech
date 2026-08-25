--
-- PostgreSQL database dump
--

\restrict HVpW9TmQDFJ8LXUCuIPqOgFGPgI5ezrxYT5YC6KBNSYyhwxjaCLhIw7MiTifcDx

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

-- Started on 2026-08-17 18:56:36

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
-- TOC entry 5 (class 2615 OID 16530)
-- Name: auth; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA auth;


ALTER SCHEMA auth OWNER TO postgres;

--
-- TOC entry 13 (class 2615 OID 18083)
-- Name: comercial; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA comercial;


ALTER SCHEMA comercial OWNER TO postgres;

--
-- TOC entry 12 (class 2615 OID 18082)
-- Name: extraccion; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA extraccion;


ALTER SCHEMA extraccion OWNER TO postgres;

--
-- TOC entry 14 (class 2615 OID 18084)
-- Name: finanzas; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA finanzas;


ALTER SCHEMA finanzas OWNER TO postgres;

--
-- TOC entry 6 (class 2615 OID 18076)
-- Name: general; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA general;


ALTER SCHEMA general OWNER TO postgres;

--
-- TOC entry 9 (class 2615 OID 18079)
-- Name: inventario; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA inventario;


ALTER SCHEMA inventario OWNER TO postgres;

--
-- TOC entry 10 (class 2615 OID 18080)
-- Name: maquinaria; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA maquinaria;


ALTER SCHEMA maquinaria OWNER TO postgres;

--
-- TOC entry 11 (class 2615 OID 18081)
-- Name: produccion; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA produccion;


ALTER SCHEMA produccion OWNER TO postgres;

--
-- TOC entry 15 (class 2615 OID 18085)
-- Name: rrhh; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA rrhh;


ALTER SCHEMA rrhh OWNER TO postgres;

--
-- TOC entry 8 (class 2615 OID 18078)
-- Name: seguridad; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA seguridad;


ALTER SCHEMA seguridad OWNER TO postgres;

--
-- TOC entry 7 (class 2615 OID 18077)
-- Name: terceros; Type: SCHEMA; Schema: -; Owner: postgres
--

CREATE SCHEMA terceros;


ALTER SCHEMA terceros OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 230 (class 1259 OID 16532)
-- Name: roles; Type: TABLE; Schema: auth; Owner: postgres
--

CREATE TABLE auth.roles (
    id integer NOT NULL,
    name character varying(50) NOT NULL,
    description character varying(100),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    desciption character varying(100),
    create_at date
);


ALTER TABLE auth.roles OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 16531)
-- Name: roles_id_seq; Type: SEQUENCE; Schema: auth; Owner: postgres
--

ALTER TABLE auth.roles ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME auth.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 232 (class 1259 OID 16544)
-- Name: users; Type: TABLE; Schema: auth; Owner: postgres
--

CREATE TABLE auth.users (
    id bigint NOT NULL,
    username character varying(50) NOT NULL,
    rol_id integer NOT NULL,
    passwd character varying(255) NOT NULL,
    active character varying(255) DEFAULT true NOT NULL,
    created_at date DEFAULT now() NOT NULL
);


ALTER TABLE auth.users OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 16543)
-- Name: users_id_seq; Type: SEQUENCE; Schema: auth; Owner: postgres
--

ALTER TABLE auth.users ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME auth.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 288 (class 1259 OID 18991)
-- Name: compra_detalle; Type: TABLE; Schema: comercial; Owner: postgres
--

CREATE TABLE comercial.compra_detalle (
    id bigint NOT NULL,
    compra_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL,
    costo_unitario numeric(10,4) NOT NULL,
    subtotal numeric(12,2) NOT NULL
);


ALTER TABLE comercial.compra_detalle OWNER TO postgres;

--
-- TOC entry 287 (class 1259 OID 18990)
-- Name: compra_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: postgres
--

CREATE SEQUENCE comercial.compra_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compra_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5567 (class 0 OID 0)
-- Dependencies: 287
-- Name: compra_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: postgres
--

ALTER SEQUENCE comercial.compra_detalle_id_seq OWNED BY comercial.compra_detalle.id;


--
-- TOC entry 286 (class 1259 OID 18945)
-- Name: compras; Type: TABLE; Schema: comercial; Owner: postgres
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
    CONSTRAINT compras_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'recibida'::character varying, 'anulada'::character varying])::text[]))),
    CONSTRAINT compras_forma_pago_check CHECK (((forma_pago)::text = ANY ((ARRAY['contado'::character varying, 'credito'::character varying])::text[])))
);


ALTER TABLE comercial.compras OWNER TO postgres;

--
-- TOC entry 285 (class 1259 OID 18944)
-- Name: compras_id_seq; Type: SEQUENCE; Schema: comercial; Owner: postgres
--

CREATE SEQUENCE comercial.compras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.compras_id_seq OWNER TO postgres;

--
-- TOC entry 5568 (class 0 OID 0)
-- Dependencies: 285
-- Name: compras_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: postgres
--

ALTER SEQUENCE comercial.compras_id_seq OWNED BY comercial.compras.id;


--
-- TOC entry 284 (class 1259 OID 18879)
-- Name: venta_detalle; Type: TABLE; Schema: comercial; Owner: postgres
--

CREATE TABLE comercial.venta_detalle (
    id bigint NOT NULL,
    venta_id bigint NOT NULL,
    producto_id bigint,
    maquinaria_id bigint NOT NULL,
    alquiler_detalle_id bigint,
    descripcion character varying(200),
    cantidad numeric(12,3),
    precio_unitario numeric(10,2),
    subtotal numeric(12,2)
);


ALTER TABLE comercial.venta_detalle OWNER TO postgres;

--
-- TOC entry 283 (class 1259 OID 18878)
-- Name: venta_detalle_id_seq; Type: SEQUENCE; Schema: comercial; Owner: postgres
--

CREATE SEQUENCE comercial.venta_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.venta_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5569 (class 0 OID 0)
-- Dependencies: 283
-- Name: venta_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: postgres
--

ALTER SEQUENCE comercial.venta_detalle_id_seq OWNED BY comercial.venta_detalle.id;


--
-- TOC entry 282 (class 1259 OID 18786)
-- Name: ventas; Type: TABLE; Schema: comercial; Owner: postgres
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
    CONSTRAINT ventas_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'pagada'::character varying, 'anulada'::character varying])::text[]))),
    CONSTRAINT ventas_forma_pago_check CHECK (((forma_pago)::text = ANY ((ARRAY['contado'::character varying, 'credito'::character varying, 'yape'::character varying, 'bcp'::character varying])::text[]))),
    CONSTRAINT ventas_tipo_venta_check CHECK (((tipo_venta)::text = ANY ((ARRAY['bloques'::character varying, 'agregados'::character varying, 'alquiler_maquinaria'::character varying, 'mixto'::character varying])::text[])))
);


ALTER TABLE comercial.ventas OWNER TO postgres;

--
-- TOC entry 281 (class 1259 OID 18785)
-- Name: ventas_id_seq; Type: SEQUENCE; Schema: comercial; Owner: postgres
--

CREATE SEQUENCE comercial.ventas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE comercial.ventas_id_seq OWNER TO postgres;

--
-- TOC entry 5570 (class 0 OID 0)
-- Dependencies: 281
-- Name: ventas_id_seq; Type: SEQUENCE OWNED BY; Schema: comercial; Owner: postgres
--

ALTER SEQUENCE comercial.ventas_id_seq OWNED BY comercial.ventas.id;


--
-- TOC entry 280 (class 1259 OID 18670)
-- Name: registros_extraccion; Type: TABLE; Schema: extraccion; Owner: postgres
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
    unidad_medida_id bigint NOT NULL,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE extraccion.registros_extraccion OWNER TO postgres;

--
-- TOC entry 279 (class 1259 OID 18669)
-- Name: registros_extraccion_id_seq; Type: SEQUENCE; Schema: extraccion; Owner: postgres
--

CREATE SEQUENCE extraccion.registros_extraccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNER TO postgres;

--
-- TOC entry 5571 (class 0 OID 0)
-- Dependencies: 279
-- Name: registros_extraccion_id_seq; Type: SEQUENCE OWNED BY; Schema: extraccion; Owner: postgres
--

ALTER SEQUENCE extraccion.registros_extraccion_id_seq OWNED BY extraccion.registros_extraccion.id;


--
-- TOC entry 290 (class 1259 OID 19037)
-- Name: categorias_gasto; Type: TABLE; Schema: finanzas; Owner: postgres
--

CREATE TABLE finanzas.categorias_gasto (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    tipo character varying(30),
    CONSTRAINT categorias_gasto_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['produccion'::character varying, 'extraccion'::character varying, 'administrativo'::character varying, 'maquinaria'::character varying, 'otro'::character varying])::text[])))
);


ALTER TABLE finanzas.categorias_gasto OWNER TO postgres;

--
-- TOC entry 289 (class 1259 OID 19036)
-- Name: categorias_gasto_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.categorias_gasto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNER TO postgres;

--
-- TOC entry 5572 (class 0 OID 0)
-- Dependencies: 289
-- Name: categorias_gasto_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.categorias_gasto_id_seq OWNED BY finanzas.categorias_gasto.id;


--
-- TOC entry 296 (class 1259 OID 19111)
-- Name: cuentas_financieras; Type: TABLE; Schema: finanzas; Owner: postgres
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
    CONSTRAINT cuentas_financieras_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['banco'::character varying, 'caja'::character varying])::text[])))
);


ALTER TABLE finanzas.cuentas_financieras OWNER TO postgres;

--
-- TOC entry 295 (class 1259 OID 19110)
-- Name: cuentas_financieras_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.cuentas_financieras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNER TO postgres;

--
-- TOC entry 5573 (class 0 OID 0)
-- Dependencies: 295
-- Name: cuentas_financieras_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.cuentas_financieras_id_seq OWNED BY finanzas.cuentas_financieras.id;


--
-- TOC entry 300 (class 1259 OID 19168)
-- Name: cuentas_por_cobrar; Type: TABLE; Schema: finanzas; Owner: postgres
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
    CONSTRAINT cuentas_por_cobrar_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'parcial'::character varying, 'pagado'::character varying, 'vencido'::character varying])::text[])))
);


ALTER TABLE finanzas.cuentas_por_cobrar OWNER TO postgres;

--
-- TOC entry 299 (class 1259 OID 19167)
-- Name: cuentas_por_cobrar_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.cuentas_por_cobrar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNER TO postgres;

--
-- TOC entry 5574 (class 0 OID 0)
-- Dependencies: 299
-- Name: cuentas_por_cobrar_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.cuentas_por_cobrar_id_seq OWNED BY finanzas.cuentas_por_cobrar.id;


--
-- TOC entry 302 (class 1259 OID 19192)
-- Name: cuentas_por_pagar; Type: TABLE; Schema: finanzas; Owner: postgres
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
    CONSTRAINT cuentas_por_pagar_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'parcial'::character varying, 'pagado'::character varying, 'vencido'::character varying])::text[])))
);


ALTER TABLE finanzas.cuentas_por_pagar OWNER TO postgres;

--
-- TOC entry 301 (class 1259 OID 19191)
-- Name: cuentas_por_pagar_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.cuentas_por_pagar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNER TO postgres;

--
-- TOC entry 5575 (class 0 OID 0)
-- Dependencies: 301
-- Name: cuentas_por_pagar_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.cuentas_por_pagar_id_seq OWNED BY finanzas.cuentas_por_pagar.id;


--
-- TOC entry 294 (class 1259 OID 19094)
-- Name: gasto_detalle; Type: TABLE; Schema: finanzas; Owner: postgres
--

CREATE TABLE finanzas.gasto_detalle (
    id bigint NOT NULL,
    gasto_id bigint NOT NULL,
    descripcion character varying(200),
    cantidad numeric(10,2) DEFAULT 1,
    monto numeric(12,2) NOT NULL
);


ALTER TABLE finanzas.gasto_detalle OWNER TO postgres;

--
-- TOC entry 293 (class 1259 OID 19093)
-- Name: gasto_detalle_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.gasto_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5576 (class 0 OID 0)
-- Dependencies: 293
-- Name: gasto_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.gasto_detalle_id_seq OWNED BY finanzas.gasto_detalle.id;


--
-- TOC entry 292 (class 1259 OID 19049)
-- Name: gastos; Type: TABLE; Schema: finanzas; Owner: postgres
--

CREATE TABLE finanzas.gastos (
    id bigint NOT NULL,
    categoria_gasto_id bigint NOT NULL,
    registrado_por_id bigint NOT NULL,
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
    CONSTRAINT gastos_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'pagado'::character varying, 'anulado'::character varying])::text[]))),
    CONSTRAINT gastos_forma_pago_check CHECK (((forma_pago)::text = ANY ((ARRAY['contado'::character varying, 'credito'::character varying])::text[])))
);


ALTER TABLE finanzas.gastos OWNER TO postgres;

--
-- TOC entry 291 (class 1259 OID 19048)
-- Name: gastos_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.gastos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.gastos_id_seq OWNER TO postgres;

--
-- TOC entry 5577 (class 0 OID 0)
-- Dependencies: 291
-- Name: gastos_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.gastos_id_seq OWNED BY finanzas.gastos.id;


--
-- TOC entry 298 (class 1259 OID 19136)
-- Name: movimientos_caja_bancos; Type: TABLE; Schema: finanzas; Owner: postgres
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
    CONSTRAINT movimientos_caja_bancos_tipo_movimiento_check CHECK (((tipo_movimiento)::text = ANY ((ARRAY['ingreso'::character varying, 'egreso'::character varying])::text[])))
);


ALTER TABLE finanzas.movimientos_caja_bancos OWNER TO postgres;

--
-- TOC entry 297 (class 1259 OID 19135)
-- Name: movimientos_caja_bancos_id_seq; Type: SEQUENCE; Schema: finanzas; Owner: postgres
--

CREATE SEQUENCE finanzas.movimientos_caja_bancos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNER TO postgres;

--
-- TOC entry 5578 (class 0 OID 0)
-- Dependencies: 297
-- Name: movimientos_caja_bancos_id_seq; Type: SEQUENCE OWNED BY; Schema: finanzas; Owner: postgres
--

ALTER SEQUENCE finanzas.movimientos_caja_bancos_id_seq OWNED BY finanzas.movimientos_caja_bancos.id;


--
-- TOC entry 238 (class 1259 OID 18118)
-- Name: almacenes; Type: TABLE; Schema: general; Owner: postgres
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


ALTER TABLE general.almacenes OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 18117)
-- Name: almacenes_id_seq; Type: SEQUENCE; Schema: general; Owner: postgres
--

CREATE SEQUENCE general.almacenes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.almacenes_id_seq OWNER TO postgres;

--
-- TOC entry 5579 (class 0 OID 0)
-- Dependencies: 237
-- Name: almacenes_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: postgres
--

ALTER SEQUENCE general.almacenes_id_seq OWNED BY general.almacenes.id;


--
-- TOC entry 250 (class 1259 OID 18251)
-- Name: canteras; Type: TABLE; Schema: general; Owner: postgres
--

CREATE TABLE general.canteras (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    ubicacion character varying(250),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE general.canteras OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 18250)
-- Name: canteras_id_seq; Type: SEQUENCE; Schema: general; Owner: postgres
--

CREATE SEQUENCE general.canteras_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.canteras_id_seq OWNER TO postgres;

--
-- TOC entry 5580 (class 0 OID 0)
-- Dependencies: 249
-- Name: canteras_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: postgres
--

ALTER SEQUENCE general.canteras_id_seq OWNED BY general.canteras.id;


--
-- TOC entry 234 (class 1259 OID 18088)
-- Name: empresas; Type: TABLE; Schema: general; Owner: postgres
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


ALTER TABLE general.empresas OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 18087)
-- Name: empresas_id_seq; Type: SEQUENCE; Schema: general; Owner: postgres
--

CREATE SEQUENCE general.empresas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.empresas_id_seq OWNER TO postgres;

--
-- TOC entry 5581 (class 0 OID 0)
-- Dependencies: 233
-- Name: empresas_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: postgres
--

ALTER SEQUENCE general.empresas_id_seq OWNED BY general.empresas.id;


--
-- TOC entry 236 (class 1259 OID 18106)
-- Name: unidades_medida; Type: TABLE; Schema: general; Owner: postgres
--

CREATE TABLE general.unidades_medida (
    id bigint NOT NULL,
    codigo character varying(10) NOT NULL,
    nombre character varying(50) NOT NULL
);


ALTER TABLE general.unidades_medida OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 18105)
-- Name: unidades_medida_id_seq; Type: SEQUENCE; Schema: general; Owner: postgres
--

CREATE SEQUENCE general.unidades_medida_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE general.unidades_medida_id_seq OWNER TO postgres;

--
-- TOC entry 5582 (class 0 OID 0)
-- Dependencies: 235
-- Name: unidades_medida_id_seq; Type: SEQUENCE OWNED BY; Schema: general; Owner: postgres
--

ALTER SEQUENCE general.unidades_medida_id_seq OWNED BY general.unidades_medida.id;


--
-- TOC entry 256 (class 1259 OID 18326)
-- Name: categorias_producto; Type: TABLE; Schema: inventario; Owner: postgres
--

CREATE TABLE inventario.categorias_producto (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    tipo character varying(30),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT categorias_producto_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['materia_prima'::character varying, 'producto_terminado'::character varying, 'agregado'::character varying, 'insumo'::character varying, 'repuesto'::character varying])::text[])))
);


ALTER TABLE inventario.categorias_producto OWNER TO postgres;

--
-- TOC entry 255 (class 1259 OID 18325)
-- Name: categorias_producto_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.categorias_producto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.categorias_producto_id_seq OWNER TO postgres;

--
-- TOC entry 5583 (class 0 OID 0)
-- Dependencies: 255
-- Name: categorias_producto_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.categorias_producto_id_seq OWNED BY inventario.categorias_producto.id;


--
-- TOC entry 264 (class 1259 OID 18411)
-- Name: kardex_inventario; Type: TABLE; Schema: inventario; Owner: postgres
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


ALTER TABLE inventario.kardex_inventario OWNER TO postgres;

--
-- TOC entry 263 (class 1259 OID 18410)
-- Name: kardex_inventario_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.kardex_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNER TO postgres;

--
-- TOC entry 5584 (class 0 OID 0)
-- Dependencies: 263
-- Name: kardex_inventario_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.kardex_inventario_id_seq OWNED BY inventario.kardex_inventario.id;


--
-- TOC entry 258 (class 1259 OID 18341)
-- Name: productos; Type: TABLE; Schema: inventario; Owner: postgres
--

CREATE TABLE inventario.productos (
    id bigint NOT NULL,
    codigo character varying(30) NOT NULL,
    nombre character varying(150) NOT NULL,
    categoria_id bigint,
    unidad_medida_id bigint NOT NULL,
    tipo character varying(30),
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT productos_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['materia_prima'::character varying, 'bloque'::character varying, 'agregado'::character varying, 'insumo'::character varying, 'otro'::character varying])::text[])))
);


ALTER TABLE inventario.productos OWNER TO postgres;

--
-- TOC entry 257 (class 1259 OID 18340)
-- Name: productos_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.productos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.productos_id_seq OWNER TO postgres;

--
-- TOC entry 5585 (class 0 OID 0)
-- Dependencies: 257
-- Name: productos_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.productos_id_seq OWNED BY inventario.productos.id;


--
-- TOC entry 260 (class 1259 OID 18370)
-- Name: stock_almacen; Type: TABLE; Schema: inventario; Owner: postgres
--

CREATE TABLE inventario.stock_almacen (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) DEFAULT 0 NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE inventario.stock_almacen OWNER TO postgres;

--
-- TOC entry 259 (class 1259 OID 18369)
-- Name: stock_almacen_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.stock_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.stock_almacen_id_seq OWNER TO postgres;

--
-- TOC entry 5586 (class 0 OID 0)
-- Dependencies: 259
-- Name: stock_almacen_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.stock_almacen_id_seq OWNED BY inventario.stock_almacen.id;


--
-- TOC entry 262 (class 1259 OID 18397)
-- Name: tipos_movimiento_inventario; Type: TABLE; Schema: inventario; Owner: postgres
--

CREATE TABLE inventario.tipos_movimiento_inventario (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(80) NOT NULL,
    naturaleza character varying(10) NOT NULL,
    CONSTRAINT tipos_movimiento_inventario_naturaleza_check CHECK (((naturaleza)::text = ANY ((ARRAY['entrada'::character varying, 'salida'::character varying])::text[])))
);


ALTER TABLE inventario.tipos_movimiento_inventario OWNER TO postgres;

--
-- TOC entry 261 (class 1259 OID 18396)
-- Name: tipos_movimiento_inventario_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.tipos_movimiento_inventario_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNER TO postgres;

--
-- TOC entry 5587 (class 0 OID 0)
-- Dependencies: 261
-- Name: tipos_movimiento_inventario_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.tipos_movimiento_inventario_id_seq OWNED BY inventario.tipos_movimiento_inventario.id;


--
-- TOC entry 268 (class 1259 OID 18485)
-- Name: transferencia_detalle; Type: TABLE; Schema: inventario; Owner: postgres
--

CREATE TABLE inventario.transferencia_detalle (
    id bigint NOT NULL,
    transferencia_id bigint NOT NULL,
    producto_id bigint NOT NULL,
    cantidad numeric(14,3) NOT NULL
);


ALTER TABLE inventario.transferencia_detalle OWNER TO postgres;

--
-- TOC entry 267 (class 1259 OID 18484)
-- Name: transferencia_detalle_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.transferencia_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5588 (class 0 OID 0)
-- Dependencies: 267
-- Name: transferencia_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.transferencia_detalle_id_seq OWNED BY inventario.transferencia_detalle.id;


--
-- TOC entry 266 (class 1259 OID 18451)
-- Name: transferencias_almacen; Type: TABLE; Schema: inventario; Owner: postgres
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
    CONSTRAINT transferencias_almacen_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'en_transito'::character varying, 'completada'::character varying, 'anulada'::character varying])::text[])))
);


ALTER TABLE inventario.transferencias_almacen OWNER TO postgres;

--
-- TOC entry 265 (class 1259 OID 18450)
-- Name: transferencias_almacen_id_seq; Type: SEQUENCE; Schema: inventario; Owner: postgres
--

CREATE SEQUENCE inventario.transferencias_almacen_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNER TO postgres;

--
-- TOC entry 5589 (class 0 OID 0)
-- Dependencies: 265
-- Name: transferencias_almacen_id_seq; Type: SEQUENCE OWNED BY; Schema: inventario; Owner: postgres
--

ALTER SEQUENCE inventario.transferencias_almacen_id_seq OWNED BY inventario.transferencias_almacen.id;


--
-- TOC entry 272 (class 1259 OID 18518)
-- Name: maquinas; Type: TABLE; Schema: maquinaria; Owner: postgres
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
    CONSTRAINT maquinas_estado_check CHECK (((estado)::text = ANY ((ARRAY['disponible'::character varying, 'alquilada'::character varying, 'mantenimiento'::character varying, 'inactiva'::character varying])::text[])))
);


ALTER TABLE maquinaria.maquinas OWNER TO postgres;

--
-- TOC entry 271 (class 1259 OID 18517)
-- Name: maquinas_id_seq; Type: SEQUENCE; Schema: maquinaria; Owner: postgres
--

CREATE SEQUENCE maquinaria.maquinas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.maquinas_id_seq OWNER TO postgres;

--
-- TOC entry 5590 (class 0 OID 0)
-- Dependencies: 271
-- Name: maquinas_id_seq; Type: SEQUENCE OWNED BY; Schema: maquinaria; Owner: postgres
--

ALTER SEQUENCE maquinaria.maquinas_id_seq OWNED BY maquinaria.maquinas.id;


--
-- TOC entry 270 (class 1259 OID 18506)
-- Name: tipos_maquina; Type: TABLE; Schema: maquinaria; Owner: postgres
--

CREATE TABLE maquinaria.tipos_maquina (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL
);


ALTER TABLE maquinaria.tipos_maquina OWNER TO postgres;

--
-- TOC entry 269 (class 1259 OID 18505)
-- Name: tipos_maquina_id_seq; Type: SEQUENCE; Schema: maquinaria; Owner: postgres
--

CREATE SEQUENCE maquinaria.tipos_maquina_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNER TO postgres;

--
-- TOC entry 5591 (class 0 OID 0)
-- Dependencies: 269
-- Name: tipos_maquina_id_seq; Type: SEQUENCE OWNED BY; Schema: maquinaria; Owner: postgres
--

ALTER SEQUENCE maquinaria.tipos_maquina_id_seq OWNED BY maquinaria.tipos_maquina.id;


--
-- TOC entry 278 (class 1259 OID 18649)
-- Name: produccion_consumo; Type: TABLE; Schema: produccion; Owner: postgres
--

CREATE TABLE produccion.produccion_consumo (
    id bigint NOT NULL,
    produccion_detalle_id bigint NOT NULL,
    insumo_id bigint NOT NULL,
    cantidad_consumida numeric(14,4) NOT NULL
);


ALTER TABLE produccion.produccion_consumo OWNER TO postgres;

--
-- TOC entry 277 (class 1259 OID 18648)
-- Name: produccion_consumo_id_seq; Type: SEQUENCE; Schema: produccion; Owner: postgres
--

CREATE SEQUENCE produccion.produccion_consumo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNER TO postgres;

--
-- TOC entry 5592 (class 0 OID 0)
-- Dependencies: 277
-- Name: produccion_consumo_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: postgres
--

ALTER SEQUENCE produccion.produccion_consumo_id_seq OWNED BY produccion.produccion_consumo.id;


--
-- TOC entry 276 (class 1259 OID 18623)
-- Name: produccion_detalle; Type: TABLE; Schema: produccion; Owner: postgres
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


ALTER TABLE produccion.produccion_detalle OWNER TO postgres;

--
-- TOC entry 275 (class 1259 OID 18622)
-- Name: produccion_detalle_id_seq; Type: SEQUENCE; Schema: produccion; Owner: postgres
--

CREATE SEQUENCE produccion.produccion_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5593 (class 0 OID 0)
-- Dependencies: 275
-- Name: produccion_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: postgres
--

ALTER SEQUENCE produccion.produccion_detalle_id_seq OWNED BY produccion.produccion_detalle.id;


--
-- TOC entry 274 (class 1259 OID 18597)
-- Name: registros_produccion; Type: TABLE; Schema: produccion; Owner: postgres
--

CREATE TABLE produccion.registros_produccion (
    id bigint NOT NULL,
    almacen_id bigint NOT NULL,
    fecha date,
    responsable_id bigint,
    observaciones text,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE produccion.registros_produccion OWNER TO postgres;

--
-- TOC entry 273 (class 1259 OID 18596)
-- Name: registros_produccion_id_seq; Type: SEQUENCE; Schema: produccion; Owner: postgres
--

CREATE SEQUENCE produccion.registros_produccion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE produccion.registros_produccion_id_seq OWNER TO postgres;

--
-- TOC entry 5594 (class 0 OID 0)
-- Dependencies: 273
-- Name: registros_produccion_id_seq; Type: SEQUENCE OWNED BY; Schema: produccion; Owner: postgres
--

ALTER SEQUENCE produccion.registros_produccion_id_seq OWNED BY produccion.registros_produccion.id;


--
-- TOC entry 312 (class 1259 OID 19323)
-- Name: adelantos_sueldo; Type: TABLE; Schema: rrhh; Owner: postgres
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
    CONSTRAINT adelantos_sueldo_estado_check CHECK (((estado)::text = ANY ((ARRAY['pendiente'::character varying, 'descontado'::character varying, 'anulado'::character varying])::text[])))
);


ALTER TABLE rrhh.adelantos_sueldo OWNER TO postgres;

--
-- TOC entry 311 (class 1259 OID 19322)
-- Name: adelantos_sueldo_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.adelantos_sueldo_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNER TO postgres;

--
-- TOC entry 5595 (class 0 OID 0)
-- Dependencies: 311
-- Name: adelantos_sueldo_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.adelantos_sueldo_id_seq OWNED BY rrhh.adelantos_sueldo.id;


--
-- TOC entry 240 (class 1259 OID 18140)
-- Name: cargos; Type: TABLE; Schema: rrhh; Owner: postgres
--

CREATE TABLE rrhh.cargos (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    sueldo_referencial numeric(10,2)
);


ALTER TABLE rrhh.cargos OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 18139)
-- Name: cargos_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.cargos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.cargos_id_seq OWNER TO postgres;

--
-- TOC entry 5596 (class 0 OID 0)
-- Dependencies: 239
-- Name: cargos_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.cargos_id_seq OWNED BY rrhh.cargos.id;


--
-- TOC entry 304 (class 1259 OID 19226)
-- Name: conceptos_planilla; Type: TABLE; Schema: rrhh; Owner: postgres
--

CREATE TABLE rrhh.conceptos_planilla (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    nombre character varying(100) NOT NULL,
    tipo character varying(15) NOT NULL,
    afecta_essalud boolean DEFAULT false NOT NULL,
    afecta_renta boolean DEFAULT false NOT NULL,
    CONSTRAINT conceptos_planilla_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['ingreso'::character varying, 'descuento'::character varying, 'aporte'::character varying])::text[])))
);


ALTER TABLE rrhh.conceptos_planilla OWNER TO postgres;

--
-- TOC entry 303 (class 1259 OID 19225)
-- Name: conceptos_planilla_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.conceptos_planilla_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNER TO postgres;

--
-- TOC entry 5597 (class 0 OID 0)
-- Dependencies: 303
-- Name: conceptos_planilla_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.conceptos_planilla_id_seq OWNED BY rrhh.conceptos_planilla.id;


--
-- TOC entry 308 (class 1259 OID 19274)
-- Name: planilla_detalle; Type: TABLE; Schema: rrhh; Owner: postgres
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


ALTER TABLE rrhh.planilla_detalle OWNER TO postgres;

--
-- TOC entry 310 (class 1259 OID 19302)
-- Name: planilla_detalle_conceptos; Type: TABLE; Schema: rrhh; Owner: postgres
--

CREATE TABLE rrhh.planilla_detalle_conceptos (
    id bigint NOT NULL,
    planilla_detalle_id bigint NOT NULL,
    concepto_id bigint NOT NULL,
    monto numeric(10,2) NOT NULL
);


ALTER TABLE rrhh.planilla_detalle_conceptos OWNER TO postgres;

--
-- TOC entry 309 (class 1259 OID 19301)
-- Name: planilla_detalle_conceptos_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.planilla_detalle_conceptos_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNER TO postgres;

--
-- TOC entry 5598 (class 0 OID 0)
-- Dependencies: 309
-- Name: planilla_detalle_conceptos_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.planilla_detalle_conceptos_id_seq OWNED BY rrhh.planilla_detalle_conceptos.id;


--
-- TOC entry 307 (class 1259 OID 19273)
-- Name: planilla_detalle_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.planilla_detalle_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNER TO postgres;

--
-- TOC entry 5599 (class 0 OID 0)
-- Dependencies: 307
-- Name: planilla_detalle_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.planilla_detalle_id_seq OWNED BY rrhh.planilla_detalle.id;


--
-- TOC entry 306 (class 1259 OID 19244)
-- Name: planillas; Type: TABLE; Schema: rrhh; Owner: postgres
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
    CONSTRAINT planillas_estado_check CHECK (((estado)::text = ANY ((ARRAY['borrador'::character varying, 'procesada'::character varying, 'pagada'::character varying, 'anulada'::character varying])::text[])))
);


ALTER TABLE rrhh.planillas OWNER TO postgres;

--
-- TOC entry 305 (class 1259 OID 19243)
-- Name: planillas_id_seq; Type: SEQUENCE; Schema: rrhh; Owner: postgres
--

CREATE SEQUENCE rrhh.planillas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE rrhh.planillas_id_seq OWNER TO postgres;

--
-- TOC entry 5600 (class 0 OID 0)
-- Dependencies: 305
-- Name: planillas_id_seq; Type: SEQUENCE OWNED BY; Schema: rrhh; Owner: postgres
--

ALTER SEQUENCE rrhh.planillas_id_seq OWNED BY rrhh.planillas.id;


--
-- TOC entry 252 (class 1259 OID 18287)
-- Name: roles; Type: TABLE; Schema: seguridad; Owner: postgres
--

CREATE TABLE seguridad.roles (
    id bigint NOT NULL,
    nombre character varying(50) NOT NULL,
    descripcion character varying(200)
);


ALTER TABLE seguridad.roles OWNER TO postgres;

--
-- TOC entry 251 (class 1259 OID 18286)
-- Name: roles_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: postgres
--

CREATE SEQUENCE seguridad.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.roles_id_seq OWNER TO postgres;

--
-- TOC entry 5601 (class 0 OID 0)
-- Dependencies: 251
-- Name: roles_id_seq; Type: SEQUENCE OWNED BY; Schema: seguridad; Owner: postgres
--

ALTER SEQUENCE seguridad.roles_id_seq OWNED BY seguridad.roles.id;


--
-- TOC entry 254 (class 1259 OID 18298)
-- Name: usuarios; Type: TABLE; Schema: seguridad; Owner: postgres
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


ALTER TABLE seguridad.usuarios OWNER TO postgres;

--
-- TOC entry 253 (class 1259 OID 18297)
-- Name: usuarios_id_seq; Type: SEQUENCE; Schema: seguridad; Owner: postgres
--

CREATE SEQUENCE seguridad.usuarios_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE seguridad.usuarios_id_seq OWNER TO postgres;

--
-- TOC entry 5602 (class 0 OID 0)
-- Dependencies: 253
-- Name: usuarios_id_seq; Type: SEQUENCE OWNED BY; Schema: seguridad; Owner: postgres
--

ALTER SEQUENCE seguridad.usuarios_id_seq OWNED BY seguridad.usuarios.id;


--
-- TOC entry 244 (class 1259 OID 18186)
-- Name: clientes; Type: TABLE; Schema: terceros; Owner: postgres
--

CREATE TABLE terceros.clientes (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    codigo_cliente character varying(20),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.clientes OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 18185)
-- Name: clientes_id_seq; Type: SEQUENCE; Schema: terceros; Owner: postgres
--

CREATE SEQUENCE terceros.clientes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.clientes_id_seq OWNER TO postgres;

--
-- TOC entry 5603 (class 0 OID 0)
-- Dependencies: 243
-- Name: clientes_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: postgres
--

ALTER SEQUENCE terceros.clientes_id_seq OWNED BY terceros.clientes.id;


--
-- TOC entry 248 (class 1259 OID 18224)
-- Name: empleados; Type: TABLE; Schema: terceros; Owner: postgres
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
    CONSTRAINT empleados_tipo_contrato_check CHECK (((tipo_contrato)::text = ANY ((ARRAY['planilla'::character varying, 'recibo_honorarios'::character varying, 'temporal'::character varying])::text[])))
);


ALTER TABLE terceros.empleados OWNER TO postgres;

--
-- TOC entry 247 (class 1259 OID 18223)
-- Name: empleados_id_seq; Type: SEQUENCE; Schema: terceros; Owner: postgres
--

CREATE SEQUENCE terceros.empleados_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.empleados_id_seq OWNER TO postgres;

--
-- TOC entry 5604 (class 0 OID 0)
-- Dependencies: 247
-- Name: empleados_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: postgres
--

ALTER SEQUENCE terceros.empleados_id_seq OWNED BY terceros.empleados.id;


--
-- TOC entry 242 (class 1259 OID 18169)
-- Name: personas; Type: TABLE; Schema: terceros; Owner: postgres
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


ALTER TABLE terceros.personas OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 18168)
-- Name: personas_id_seq; Type: SEQUENCE; Schema: terceros; Owner: postgres
--

CREATE SEQUENCE terceros.personas_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.personas_id_seq OWNER TO postgres;

--
-- TOC entry 5605 (class 0 OID 0)
-- Dependencies: 241
-- Name: personas_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: postgres
--

ALTER SEQUENCE terceros.personas_id_seq OWNED BY terceros.personas.id;


--
-- TOC entry 246 (class 1259 OID 18206)
-- Name: proveedores; Type: TABLE; Schema: terceros; Owner: postgres
--

CREATE TABLE terceros.proveedores (
    id bigint NOT NULL,
    persona_id bigint NOT NULL,
    categoria character varying(50),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE terceros.proveedores OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 18205)
-- Name: proveedores_id_seq; Type: SEQUENCE; Schema: terceros; Owner: postgres
--

CREATE SEQUENCE terceros.proveedores_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE terceros.proveedores_id_seq OWNER TO postgres;

--
-- TOC entry 5606 (class 0 OID 0)
-- Dependencies: 245
-- Name: proveedores_id_seq; Type: SEQUENCE OWNED BY; Schema: terceros; Owner: postgres
--

ALTER SEQUENCE terceros.proveedores_id_seq OWNED BY terceros.proveedores.id;


--
-- TOC entry 5153 (class 2604 OID 18994)
-- Name: compra_detalle id; Type: DEFAULT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compra_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.compra_detalle_id_seq'::regclass);


--
-- TOC entry 5145 (class 2604 OID 18948)
-- Name: compras id; Type: DEFAULT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras ALTER COLUMN id SET DEFAULT nextval('comercial.compras_id_seq'::regclass);


--
-- TOC entry 5144 (class 2604 OID 18882)
-- Name: venta_detalle id; Type: DEFAULT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.venta_detalle ALTER COLUMN id SET DEFAULT nextval('comercial.venta_detalle_id_seq'::regclass);


--
-- TOC entry 5135 (class 2604 OID 18789)
-- Name: ventas id; Type: DEFAULT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.ventas ALTER COLUMN id SET DEFAULT nextval('comercial.ventas_id_seq'::regclass);


--
-- TOC entry 5132 (class 2604 OID 18673)
-- Name: registros_extraccion id; Type: DEFAULT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion ALTER COLUMN id SET DEFAULT nextval('extraccion.registros_extraccion_id_seq'::regclass);


--
-- TOC entry 5154 (class 2604 OID 19040)
-- Name: categorias_gasto id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.categorias_gasto ALTER COLUMN id SET DEFAULT nextval('finanzas.categorias_gasto_id_seq'::regclass);


--
-- TOC entry 5162 (class 2604 OID 19114)
-- Name: cuentas_financieras id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_financieras ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_financieras_id_seq'::regclass);


--
-- TOC entry 5169 (class 2604 OID 19171)
-- Name: cuentas_por_cobrar id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_cobrar_id_seq'::regclass);


--
-- TOC entry 5174 (class 2604 OID 19195)
-- Name: cuentas_por_pagar id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar ALTER COLUMN id SET DEFAULT nextval('finanzas.cuentas_por_pagar_id_seq'::regclass);


--
-- TOC entry 5160 (class 2604 OID 19097)
-- Name: gasto_detalle id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gasto_detalle ALTER COLUMN id SET DEFAULT nextval('finanzas.gasto_detalle_id_seq'::regclass);


--
-- TOC entry 5155 (class 2604 OID 19052)
-- Name: gastos id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos ALTER COLUMN id SET DEFAULT nextval('finanzas.gastos_id_seq'::regclass);


--
-- TOC entry 5166 (class 2604 OID 19139)
-- Name: movimientos_caja_bancos id; Type: DEFAULT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos ALTER COLUMN id SET DEFAULT nextval('finanzas.movimientos_caja_bancos_id_seq'::regclass);


--
-- TOC entry 5078 (class 2604 OID 18121)
-- Name: almacenes id; Type: DEFAULT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.almacenes ALTER COLUMN id SET DEFAULT nextval('general.almacenes_id_seq'::regclass);


--
-- TOC entry 5092 (class 2604 OID 18254)
-- Name: canteras id; Type: DEFAULT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.canteras ALTER COLUMN id SET DEFAULT nextval('general.canteras_id_seq'::regclass);


--
-- TOC entry 5074 (class 2604 OID 18091)
-- Name: empresas id; Type: DEFAULT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.empresas ALTER COLUMN id SET DEFAULT nextval('general.empresas_id_seq'::regclass);


--
-- TOC entry 5077 (class 2604 OID 18109)
-- Name: unidades_medida id; Type: DEFAULT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.unidades_medida ALTER COLUMN id SET DEFAULT nextval('general.unidades_medida_id_seq'::regclass);


--
-- TOC entry 5100 (class 2604 OID 18329)
-- Name: categorias_producto id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.categorias_producto ALTER COLUMN id SET DEFAULT nextval('inventario.categorias_producto_id_seq'::regclass);


--
-- TOC entry 5109 (class 2604 OID 18414)
-- Name: kardex_inventario id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.kardex_inventario_id_seq'::regclass);


--
-- TOC entry 5102 (class 2604 OID 18344)
-- Name: productos id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.productos ALTER COLUMN id SET DEFAULT nextval('inventario.productos_id_seq'::regclass);


--
-- TOC entry 5105 (class 2604 OID 18373)
-- Name: stock_almacen id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.stock_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.stock_almacen_id_seq'::regclass);


--
-- TOC entry 5108 (class 2604 OID 18400)
-- Name: tipos_movimiento_inventario id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario ALTER COLUMN id SET DEFAULT nextval('inventario.tipos_movimiento_inventario_id_seq'::regclass);


--
-- TOC entry 5116 (class 2604 OID 18488)
-- Name: transferencia_detalle id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencia_detalle ALTER COLUMN id SET DEFAULT nextval('inventario.transferencia_detalle_id_seq'::regclass);


--
-- TOC entry 5112 (class 2604 OID 18454)
-- Name: transferencias_almacen id; Type: DEFAULT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencias_almacen ALTER COLUMN id SET DEFAULT nextval('inventario.transferencias_almacen_id_seq'::regclass);


--
-- TOC entry 5118 (class 2604 OID 18521)
-- Name: maquinas id; Type: DEFAULT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.maquinas ALTER COLUMN id SET DEFAULT nextval('maquinaria.maquinas_id_seq'::regclass);


--
-- TOC entry 5117 (class 2604 OID 18509)
-- Name: tipos_maquina id; Type: DEFAULT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.tipos_maquina ALTER COLUMN id SET DEFAULT nextval('maquinaria.tipos_maquina_id_seq'::regclass);


--
-- TOC entry 5131 (class 2604 OID 18652)
-- Name: produccion_consumo id; Type: DEFAULT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_consumo ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_consumo_id_seq'::regclass);


--
-- TOC entry 5127 (class 2604 OID 18626)
-- Name: produccion_detalle id; Type: DEFAULT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_detalle ALTER COLUMN id SET DEFAULT nextval('produccion.produccion_detalle_id_seq'::regclass);


--
-- TOC entry 5124 (class 2604 OID 18600)
-- Name: registros_produccion id; Type: DEFAULT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.registros_produccion ALTER COLUMN id SET DEFAULT nextval('produccion.registros_produccion_id_seq'::regclass);


--
-- TOC entry 5195 (class 2604 OID 19326)
-- Name: adelantos_sueldo id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.adelantos_sueldo ALTER COLUMN id SET DEFAULT nextval('rrhh.adelantos_sueldo_id_seq'::regclass);


--
-- TOC entry 5081 (class 2604 OID 18143)
-- Name: cargos id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.cargos ALTER COLUMN id SET DEFAULT nextval('rrhh.cargos_id_seq'::regclass);


--
-- TOC entry 5179 (class 2604 OID 19229)
-- Name: conceptos_planilla id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.conceptos_planilla ALTER COLUMN id SET DEFAULT nextval('rrhh.conceptos_planilla_id_seq'::regclass);


--
-- TOC entry 5189 (class 2604 OID 19277)
-- Name: planilla_detalle id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_id_seq'::regclass);


--
-- TOC entry 5194 (class 2604 OID 19305)
-- Name: planilla_detalle_conceptos id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos ALTER COLUMN id SET DEFAULT nextval('rrhh.planilla_detalle_conceptos_id_seq'::regclass);


--
-- TOC entry 5182 (class 2604 OID 19247)
-- Name: planillas id; Type: DEFAULT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planillas ALTER COLUMN id SET DEFAULT nextval('rrhh.planillas_id_seq'::regclass);


--
-- TOC entry 5095 (class 2604 OID 18290)
-- Name: roles id; Type: DEFAULT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.roles ALTER COLUMN id SET DEFAULT nextval('seguridad.roles_id_seq'::regclass);


--
-- TOC entry 5096 (class 2604 OID 18301)
-- Name: usuarios id; Type: DEFAULT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios ALTER COLUMN id SET DEFAULT nextval('seguridad.usuarios_id_seq'::regclass);


--
-- TOC entry 5085 (class 2604 OID 18189)
-- Name: clientes id; Type: DEFAULT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.clientes ALTER COLUMN id SET DEFAULT nextval('terceros.clientes_id_seq'::regclass);


--
-- TOC entry 5089 (class 2604 OID 18227)
-- Name: empleados id; Type: DEFAULT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.empleados ALTER COLUMN id SET DEFAULT nextval('terceros.empleados_id_seq'::regclass);


--
-- TOC entry 5082 (class 2604 OID 18172)
-- Name: personas id; Type: DEFAULT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.personas ALTER COLUMN id SET DEFAULT nextval('terceros.personas_id_seq'::regclass);


--
-- TOC entry 5087 (class 2604 OID 18209)
-- Name: proveedores id; Type: DEFAULT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.proveedores ALTER COLUMN id SET DEFAULT nextval('terceros.proveedores_id_seq'::regclass);


--
-- TOC entry 5221 (class 2606 OID 16542)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: auth; Owner: postgres
--

ALTER TABLE ONLY auth.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 5223 (class 2606 OID 19429)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: auth; Owner: postgres
--

ALTER TABLE ONLY auth.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 5225 (class 2606 OID 16556)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: auth; Owner: postgres
--

ALTER TABLE ONLY auth.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 5227 (class 2606 OID 19422)
-- Name: users users_username_key; Type: CONSTRAINT; Schema: auth; Owner: postgres
--

ALTER TABLE ONLY auth.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- TOC entry 5319 (class 2606 OID 19002)
-- Name: compra_detalle compra_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5315 (class 2606 OID 18974)
-- Name: compras compras_codigo_key; Type: CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_codigo_key UNIQUE (codigo);


--
-- TOC entry 5317 (class 2606 OID 18972)
-- Name: compras compras_pkey; Type: CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id);


--
-- TOC entry 5313 (class 2606 OID 18887)
-- Name: venta_detalle venta_detalle_pkey; Type: CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5311 (class 2606 OID 18817)
-- Name: ventas ventas_pkey; Type: CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_pkey PRIMARY KEY (id);


--
-- TOC entry 5309 (class 2606 OID 18687)
-- Name: registros_extraccion registros_extraccion_pkey; Type: CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_pkey PRIMARY KEY (id);


--
-- TOC entry 5321 (class 2606 OID 19047)
-- Name: categorias_gasto categorias_gasto_nombre_key; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_nombre_key UNIQUE (nombre);


--
-- TOC entry 5323 (class 2606 OID 19045)
-- Name: categorias_gasto categorias_gasto_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.categorias_gasto
    ADD CONSTRAINT categorias_gasto_pkey PRIMARY KEY (id);


--
-- TOC entry 5329 (class 2606 OID 19126)
-- Name: cuentas_financieras cuentas_financieras_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_pkey PRIMARY KEY (id);


--
-- TOC entry 5333 (class 2606 OID 19185)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_pkey PRIMARY KEY (id);


--
-- TOC entry 5335 (class 2606 OID 19209)
-- Name: cuentas_por_pagar cuentas_por_pagar_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_pkey PRIMARY KEY (id);


--
-- TOC entry 5327 (class 2606 OID 19103)
-- Name: gasto_detalle gasto_detalle_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5325 (class 2606 OID 19072)
-- Name: gastos gastos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_pkey PRIMARY KEY (id);


--
-- TOC entry 5331 (class 2606 OID 19151)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_pkey; Type: CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_pkey PRIMARY KEY (id);


--
-- TOC entry 5237 (class 2606 OID 18133)
-- Name: almacenes almacenes_codigo_key; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_codigo_key UNIQUE (codigo);


--
-- TOC entry 5239 (class 2606 OID 18131)
-- Name: almacenes almacenes_pkey; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_pkey PRIMARY KEY (id);


--
-- TOC entry 5263 (class 2606 OID 18262)
-- Name: canteras canteras_pkey; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.canteras
    ADD CONSTRAINT canteras_pkey PRIMARY KEY (id);


--
-- TOC entry 5229 (class 2606 OID 18102)
-- Name: empresas empresas_pkey; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_pkey PRIMARY KEY (id);


--
-- TOC entry 5231 (class 2606 OID 18104)
-- Name: empresas empresas_ruc_key; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.empresas
    ADD CONSTRAINT empresas_ruc_key UNIQUE (ruc);


--
-- TOC entry 5233 (class 2606 OID 18116)
-- Name: unidades_medida unidades_medida_codigo_key; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_codigo_key UNIQUE (codigo);


--
-- TOC entry 5235 (class 2606 OID 18114)
-- Name: unidades_medida unidades_medida_pkey; Type: CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.unidades_medida
    ADD CONSTRAINT unidades_medida_pkey PRIMARY KEY (id);


--
-- TOC entry 5273 (class 2606 OID 18338)
-- Name: categorias_producto categorias_producto_nombre_key; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_nombre_key UNIQUE (nombre);


--
-- TOC entry 5275 (class 2606 OID 18336)
-- Name: categorias_producto categorias_producto_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.categorias_producto
    ADD CONSTRAINT categorias_producto_pkey PRIMARY KEY (id);


--
-- TOC entry 5289 (class 2606 OID 18429)
-- Name: kardex_inventario kardex_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 5277 (class 2606 OID 18357)
-- Name: productos productos_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_codigo_key UNIQUE (codigo);


--
-- TOC entry 5279 (class 2606 OID 18355)
-- Name: productos productos_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id);


--
-- TOC entry 5281 (class 2606 OID 18384)
-- Name: stock_almacen stock_almacen_almacen_id_producto_id_key; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_producto_id_key UNIQUE (almacen_id, producto_id);


--
-- TOC entry 5283 (class 2606 OID 18382)
-- Name: stock_almacen stock_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 5285 (class 2606 OID 18409)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_codigo_key; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_codigo_key UNIQUE (codigo);


--
-- TOC entry 5287 (class 2606 OID 18407)
-- Name: tipos_movimiento_inventario tipos_movimiento_inventario_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.tipos_movimiento_inventario
    ADD CONSTRAINT tipos_movimiento_inventario_pkey PRIMARY KEY (id);


--
-- TOC entry 5293 (class 2606 OID 18494)
-- Name: transferencia_detalle transferencia_detalle_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5291 (class 2606 OID 18468)
-- Name: transferencias_almacen transferencias_almacen_pkey; Type: CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_pkey PRIMARY KEY (id);


--
-- TOC entry 5299 (class 2606 OID 18537)
-- Name: maquinas maquinas_codigo_key; Type: CONSTRAINT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_codigo_key UNIQUE (codigo);


--
-- TOC entry 5301 (class 2606 OID 18535)
-- Name: maquinas maquinas_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_pkey PRIMARY KEY (id);


--
-- TOC entry 5295 (class 2606 OID 18515)
-- Name: tipos_maquina tipos_maquina_nombre_key; Type: CONSTRAINT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_nombre_key UNIQUE (nombre);


--
-- TOC entry 5297 (class 2606 OID 18513)
-- Name: tipos_maquina tipos_maquina_pkey; Type: CONSTRAINT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.tipos_maquina
    ADD CONSTRAINT tipos_maquina_pkey PRIMARY KEY (id);


--
-- TOC entry 5307 (class 2606 OID 18658)
-- Name: produccion_consumo produccion_consumo_pkey; Type: CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_pkey PRIMARY KEY (id);


--
-- TOC entry 5305 (class 2606 OID 18637)
-- Name: produccion_detalle produccion_detalle_pkey; Type: CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5303 (class 2606 OID 18610)
-- Name: registros_produccion registros_produccion_pkey; Type: CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_pkey PRIMARY KEY (id);


--
-- TOC entry 5349 (class 2606 OID 19338)
-- Name: adelantos_sueldo adelantos_sueldo_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_pkey PRIMARY KEY (id);


--
-- TOC entry 5241 (class 2606 OID 18149)
-- Name: cargos cargos_nombre_key; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_nombre_key UNIQUE (nombre);


--
-- TOC entry 5243 (class 2606 OID 18147)
-- Name: cargos cargos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.cargos
    ADD CONSTRAINT cargos_pkey PRIMARY KEY (id);


--
-- TOC entry 5337 (class 2606 OID 19242)
-- Name: conceptos_planilla conceptos_planilla_codigo_key; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_codigo_key UNIQUE (codigo);


--
-- TOC entry 5339 (class 2606 OID 19240)
-- Name: conceptos_planilla conceptos_planilla_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.conceptos_planilla
    ADD CONSTRAINT conceptos_planilla_pkey PRIMARY KEY (id);


--
-- TOC entry 5347 (class 2606 OID 19311)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_pkey PRIMARY KEY (id);


--
-- TOC entry 5345 (class 2606 OID 19290)
-- Name: planilla_detalle planilla_detalle_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_pkey PRIMARY KEY (id);


--
-- TOC entry 5341 (class 2606 OID 19267)
-- Name: planillas planillas_periodo_almacen_id_key; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_periodo_almacen_id_key UNIQUE (periodo, almacen_id);


--
-- TOC entry 5343 (class 2606 OID 19265)
-- Name: planillas planillas_pkey; Type: CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_pkey PRIMARY KEY (id);


--
-- TOC entry 5265 (class 2606 OID 18296)
-- Name: roles roles_nombre_key; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_nombre_key UNIQUE (nombre);


--
-- TOC entry 5267 (class 2606 OID 18294)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 5269 (class 2606 OID 18312)
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id);


--
-- TOC entry 5271 (class 2606 OID 18314)
-- Name: usuarios usuarios_username_key; Type: CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_username_key UNIQUE (username);


--
-- TOC entry 5249 (class 2606 OID 18199)
-- Name: clientes clientes_codigo_cliente_key; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_codigo_cliente_key UNIQUE (codigo_cliente);


--
-- TOC entry 5251 (class 2606 OID 18197)
-- Name: clientes clientes_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 5253 (class 2606 OID 18195)
-- Name: clientes clientes_pkey; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id);


--
-- TOC entry 5259 (class 2606 OID 18238)
-- Name: empleados empleados_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 5261 (class 2606 OID 18236)
-- Name: empleados empleados_pkey; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id);


--
-- TOC entry 5245 (class 2606 OID 18182)
-- Name: personas personas_pkey; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_pkey PRIMARY KEY (id);


--
-- TOC entry 5247 (class 2606 OID 18184)
-- Name: personas personas_tipo_documento_numero_documento_key; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.personas
    ADD CONSTRAINT personas_tipo_documento_numero_documento_key UNIQUE (tipo_documento, numero_documento);


--
-- TOC entry 5255 (class 2606 OID 18217)
-- Name: proveedores proveedores_persona_id_key; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_key UNIQUE (persona_id);


--
-- TOC entry 5257 (class 2606 OID 18215)
-- Name: proveedores proveedores_pkey; Type: CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id);


--
-- TOC entry 5350 (class 2606 OID 19450)
-- Name: users users_rol_id_fkey; Type: FK CONSTRAINT; Schema: auth; Owner: postgres
--

ALTER TABLE ONLY auth.users
    ADD CONSTRAINT users_rol_id_fkey FOREIGN KEY (rol_id) REFERENCES auth.roles(id);


--
-- TOC entry 5393 (class 2606 OID 19003)
-- Name: compra_detalle compra_detalle_compra_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 5394 (class 2606 OID 19008)
-- Name: compra_detalle compra_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compra_detalle
    ADD CONSTRAINT compra_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5390 (class 2606 OID 18980)
-- Name: compras compras_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5391 (class 2606 OID 18985)
-- Name: compras compras_comprador_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_comprador_id_fkey FOREIGN KEY (comprador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5392 (class 2606 OID 18975)
-- Name: compras compras_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.compras
    ADD CONSTRAINT compras_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 5387 (class 2606 OID 18898)
-- Name: venta_detalle venta_detalle_maquinaria_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_maquinaria_id_fkey FOREIGN KEY (maquinaria_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 5388 (class 2606 OID 18893)
-- Name: venta_detalle venta_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5389 (class 2606 OID 18888)
-- Name: venta_detalle venta_detalle_venta_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.venta_detalle
    ADD CONSTRAINT venta_detalle_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 5384 (class 2606 OID 18823)
-- Name: ventas ventas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5385 (class 2606 OID 18818)
-- Name: ventas ventas_cliente_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES terceros.clientes(id);


--
-- TOC entry 5386 (class 2606 OID 18828)
-- Name: ventas ventas_vendedor_id_fkey; Type: FK CONSTRAINT; Schema: comercial; Owner: postgres
--

ALTER TABLE ONLY comercial.ventas
    ADD CONSTRAINT ventas_vendedor_id_fkey FOREIGN KEY (vendedor_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5378 (class 2606 OID 18698)
-- Name: registros_extraccion registros_extraccion_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5379 (class 2606 OID 18688)
-- Name: registros_extraccion registros_extraccion_cantera_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_cantera_id_fkey FOREIGN KEY (cantera_id) REFERENCES general.canteras(id);


--
-- TOC entry 5380 (class 2606 OID 18708)
-- Name: registros_extraccion registros_extraccion_maquina_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_maquina_id_fkey FOREIGN KEY (maquina_id) REFERENCES maquinaria.maquinas(id);


--
-- TOC entry 5381 (class 2606 OID 18703)
-- Name: registros_extraccion registros_extraccion_operador_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_operador_id_fkey FOREIGN KEY (operador_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5382 (class 2606 OID 18693)
-- Name: registros_extraccion registros_extraccion_producto_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5383 (class 2606 OID 18713)
-- Name: registros_extraccion registros_extraccion_unidad_medida_id_fkey; Type: FK CONSTRAINT; Schema: extraccion; Owner: postgres
--

ALTER TABLE ONLY extraccion.registros_extraccion
    ADD CONSTRAINT registros_extraccion_unidad_medida_id_fkey FOREIGN KEY (unidad_medida_id) REFERENCES general.unidades_medida(id);


--
-- TOC entry 5400 (class 2606 OID 19127)
-- Name: cuentas_financieras cuentas_financieras_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_financieras
    ADD CONSTRAINT cuentas_financieras_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5404 (class 2606 OID 19186)
-- Name: cuentas_por_cobrar cuentas_por_cobrar_venta_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_cobrar
    ADD CONSTRAINT cuentas_por_cobrar_venta_id_fkey FOREIGN KEY (venta_id) REFERENCES comercial.ventas(id);


--
-- TOC entry 5405 (class 2606 OID 19210)
-- Name: cuentas_por_pagar cuentas_por_pagar_compra_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_compra_id_fkey FOREIGN KEY (compra_id) REFERENCES comercial.compras(id);


--
-- TOC entry 5406 (class 2606 OID 19215)
-- Name: cuentas_por_pagar cuentas_por_pagar_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 5407 (class 2606 OID 19220)
-- Name: cuentas_por_pagar cuentas_por_pagar_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.cuentas_por_pagar
    ADD CONSTRAINT cuentas_por_pagar_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 5399 (class 2606 OID 19104)
-- Name: gasto_detalle gasto_detalle_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gasto_detalle
    ADD CONSTRAINT gasto_detalle_gasto_id_fkey FOREIGN KEY (gasto_id) REFERENCES finanzas.gastos(id);


--
-- TOC entry 5395 (class 2606 OID 19088)
-- Name: gastos gastos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5396 (class 2606 OID 19073)
-- Name: gastos gastos_categoria_gasto_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_categoria_gasto_id_fkey FOREIGN KEY (categoria_gasto_id) REFERENCES finanzas.categorias_gasto(id);


--
-- TOC entry 5397 (class 2606 OID 19083)
-- Name: gastos gastos_proveedor_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_proveedor_id_fkey FOREIGN KEY (proveedor_id) REFERENCES terceros.proveedores(id);


--
-- TOC entry 5398 (class 2606 OID 19078)
-- Name: gastos gastos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.gastos
    ADD CONSTRAINT gastos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5401 (class 2606 OID 19157)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_almacen_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5402 (class 2606 OID 19152)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_cuenta_financiera_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_cuenta_financiera_id_fkey FOREIGN KEY (cuenta_financiera_id) REFERENCES finanzas.cuentas_financieras(id);


--
-- TOC entry 5403 (class 2606 OID 19162)
-- Name: movimientos_caja_bancos movimientos_caja_bancos_registrado_por_id_fkey; Type: FK CONSTRAINT; Schema: finanzas; Owner: postgres
--

ALTER TABLE ONLY finanzas.movimientos_caja_bancos
    ADD CONSTRAINT movimientos_caja_bancos_registrado_por_id_fkey FOREIGN KEY (registrado_por_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 5351 (class 2606 OID 18134)
-- Name: almacenes almacenes_empresa_id_fkey; Type: FK CONSTRAINT; Schema: general; Owner: postgres
--

ALTER TABLE ONLY general.almacenes
    ADD CONSTRAINT almacenes_empresa_id_fkey FOREIGN KEY (empresa_id) REFERENCES general.empresas(id);


--
-- TOC entry 5362 (class 2606 OID 18430)
-- Name: kardex_inventario kardex_inventario_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5363 (class 2606 OID 18435)
-- Name: kardex_inventario kardex_inventario_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5364 (class 2606 OID 18440)
-- Name: kardex_inventario kardex_inventario_tipo_movimiento_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_tipo_movimiento_id_fkey FOREIGN KEY (tipo_movimiento_id) REFERENCES inventario.tipos_movimiento_inventario(id);


--
-- TOC entry 5365 (class 2606 OID 18445)
-- Name: kardex_inventario kardex_inventario_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.kardex_inventario
    ADD CONSTRAINT kardex_inventario_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 5358 (class 2606 OID 18358)
-- Name: productos productos_categoria_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES inventario.categorias_producto(id);


--
-- TOC entry 5359 (class 2606 OID 18363)
-- Name: productos productos_unidad_medida_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.productos
    ADD CONSTRAINT productos_unidad_medida_id_fkey FOREIGN KEY (unidad_medida_id) REFERENCES general.unidades_medida(id);


--
-- TOC entry 5360 (class 2606 OID 18385)
-- Name: stock_almacen stock_almacen_almacen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5361 (class 2606 OID 18390)
-- Name: stock_almacen stock_almacen_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.stock_almacen
    ADD CONSTRAINT stock_almacen_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5369 (class 2606 OID 18500)
-- Name: transferencia_detalle transferencia_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5370 (class 2606 OID 18495)
-- Name: transferencia_detalle transferencia_detalle_transferencia_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencia_detalle
    ADD CONSTRAINT transferencia_detalle_transferencia_id_fkey FOREIGN KEY (transferencia_id) REFERENCES inventario.transferencias_almacen(id);


--
-- TOC entry 5366 (class 2606 OID 18474)
-- Name: transferencias_almacen transferencias_almacen_almacen_destino_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_destino_id_fkey FOREIGN KEY (almacen_destino_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5367 (class 2606 OID 18469)
-- Name: transferencias_almacen transferencias_almacen_almacen_origen_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_almacen_origen_id_fkey FOREIGN KEY (almacen_origen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5368 (class 2606 OID 18479)
-- Name: transferencias_almacen transferencias_almacen_usuario_id_fkey; Type: FK CONSTRAINT; Schema: inventario; Owner: postgres
--

ALTER TABLE ONLY inventario.transferencias_almacen
    ADD CONSTRAINT transferencias_almacen_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES seguridad.usuarios(id);


--
-- TOC entry 5371 (class 2606 OID 18538)
-- Name: maquinas maquinas_tipo_maquina_id_fkey; Type: FK CONSTRAINT; Schema: maquinaria; Owner: postgres
--

ALTER TABLE ONLY maquinaria.maquinas
    ADD CONSTRAINT maquinas_tipo_maquina_id_fkey FOREIGN KEY (tipo_maquina_id) REFERENCES maquinaria.tipos_maquina(id);


--
-- TOC entry 5376 (class 2606 OID 18664)
-- Name: produccion_consumo produccion_consumo_insumo_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_insumo_id_fkey FOREIGN KEY (insumo_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5377 (class 2606 OID 18659)
-- Name: produccion_consumo produccion_consumo_produccion_detalle_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_consumo
    ADD CONSTRAINT produccion_consumo_produccion_detalle_id_fkey FOREIGN KEY (produccion_detalle_id) REFERENCES produccion.produccion_detalle(id);


--
-- TOC entry 5374 (class 2606 OID 18643)
-- Name: produccion_detalle produccion_detalle_producto_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES inventario.productos(id);


--
-- TOC entry 5375 (class 2606 OID 18638)
-- Name: produccion_detalle produccion_detalle_registro_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.produccion_detalle
    ADD CONSTRAINT produccion_detalle_registro_id_fkey FOREIGN KEY (registro_id) REFERENCES produccion.registros_produccion(id);


--
-- TOC entry 5372 (class 2606 OID 18611)
-- Name: registros_produccion registros_produccion_almacen_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5373 (class 2606 OID 18616)
-- Name: registros_produccion registros_produccion_responsable_id_fkey; Type: FK CONSTRAINT; Schema: produccion; Owner: postgres
--

ALTER TABLE ONLY produccion.registros_produccion
    ADD CONSTRAINT registros_produccion_responsable_id_fkey FOREIGN KEY (responsable_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5413 (class 2606 OID 19339)
-- Name: adelantos_sueldo adelantos_sueldo_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5414 (class 2606 OID 19344)
-- Name: adelantos_sueldo adelantos_sueldo_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.adelantos_sueldo
    ADD CONSTRAINT adelantos_sueldo_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 5411 (class 2606 OID 19317)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_concepto_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_concepto_id_fkey FOREIGN KEY (concepto_id) REFERENCES rrhh.conceptos_planilla(id);


--
-- TOC entry 5412 (class 2606 OID 19312)
-- Name: planilla_detalle_conceptos planilla_detalle_conceptos_planilla_detalle_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle_conceptos
    ADD CONSTRAINT planilla_detalle_conceptos_planilla_detalle_id_fkey FOREIGN KEY (planilla_detalle_id) REFERENCES rrhh.planilla_detalle(id);


--
-- TOC entry 5409 (class 2606 OID 19296)
-- Name: planilla_detalle planilla_detalle_empleado_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5410 (class 2606 OID 19291)
-- Name: planilla_detalle planilla_detalle_planilla_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planilla_detalle
    ADD CONSTRAINT planilla_detalle_planilla_id_fkey FOREIGN KEY (planilla_id) REFERENCES rrhh.planillas(id);


--
-- TOC entry 5408 (class 2606 OID 19268)
-- Name: planillas planillas_almacen_id_fkey; Type: FK CONSTRAINT; Schema: rrhh; Owner: postgres
--

ALTER TABLE ONLY rrhh.planillas
    ADD CONSTRAINT planillas_almacen_id_fkey FOREIGN KEY (almacen_id) REFERENCES general.almacenes(id);


--
-- TOC entry 5356 (class 2606 OID 18315)
-- Name: usuarios usuarios_empleado_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_empleado_id_fkey FOREIGN KEY (empleado_id) REFERENCES terceros.empleados(id);


--
-- TOC entry 5357 (class 2606 OID 18320)
-- Name: usuarios usuarios_role_id_fkey; Type: FK CONSTRAINT; Schema: seguridad; Owner: postgres
--

ALTER TABLE ONLY seguridad.usuarios
    ADD CONSTRAINT usuarios_role_id_fkey FOREIGN KEY (role_id) REFERENCES seguridad.roles(id);


--
-- TOC entry 5352 (class 2606 OID 18200)
-- Name: clientes clientes_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.clientes
    ADD CONSTRAINT clientes_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 5354 (class 2606 OID 18244)
-- Name: empleados empleados_cargo_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_cargo_id_fkey FOREIGN KEY (cargo_id) REFERENCES rrhh.cargos(id);


--
-- TOC entry 5355 (class 2606 OID 18239)
-- Name: empleados empleados_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.empleados
    ADD CONSTRAINT empleados_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


--
-- TOC entry 5353 (class 2606 OID 18218)
-- Name: proveedores proveedores_persona_id_fkey; Type: FK CONSTRAINT; Schema: terceros; Owner: postgres
--

ALTER TABLE ONLY terceros.proveedores
    ADD CONSTRAINT proveedores_persona_id_fkey FOREIGN KEY (persona_id) REFERENCES terceros.personas(id);


-- Completed on 2026-08-17 18:56:36

--
-- PostgreSQL database dump complete
--

\unrestrict HVpW9TmQDFJ8LXUCuIPqOgFGPgI5ezrxYT5YC6KBNSYyhwxjaCLhIw7MiTifcDx

