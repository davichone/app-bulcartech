
-- Script de creación de base de datos - PostgreSQL
-- Esquemas: general, terceros, seguridad, inventario, maquinaria,
--           produccion, extraccion, comercial, finanzas, rrhh
--
-- NOTA DE DISEÑO:
-- =====================================================================

-- =====================================================================
-- 0. ESQUEMAS
-- =====================================================================
CREATE SCHEMA IF NOT EXISTS general;
CREATE SCHEMA IF NOT EXISTS terceros;
CREATE SCHEMA IF NOT EXISTS seguridad;
CREATE SCHEMA IF NOT EXISTS inventario;
CREATE SCHEMA IF NOT EXISTS maquinaria;
CREATE SCHEMA IF NOT EXISTS produccion;
CREATE SCHEMA IF NOT EXISTS extraccion;
CREATE SCHEMA IF NOT EXISTS comercial;
CREATE SCHEMA IF NOT EXISTS finanzas;
CREATE SCHEMA IF NOT EXISTS rrhh;

-- =====================================================================
-- 1. GENERAL (parte 1: sin dependencias de terceros)
-- =====================================================================

CREATE TABLE general.empresas (
    id                  BIGSERIAL PRIMARY KEY,
    ruc                 VARCHAR(11) UNIQUE NOT NULL,
    razon_social        VARCHAR(200) NOT NULL,
    nombre_comercial    VARCHAR(150),
    direccion_fiscal    VARCHAR(250),
    telefono            VARCHAR(20),
    email               VARCHAR(150),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE general.unidades_medida (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(10) UNIQUE NOT NULL,   -- UND, KG, M3, TON, GAL, HR
    nombre              VARCHAR(50) NOT NULL
);

-- Cada almacén = una ubicación física real de la empresa (Almacén A, Almacén B, ...)
CREATE TABLE general.almacenes (
    id                  BIGSERIAL PRIMARY KEY,
    empresa_id          BIGINT NOT NULL REFERENCES general.empresas(id),
    codigo              VARCHAR(20) UNIQUE NOT NULL,
    nombre              VARCHAR(100) NOT NULL,             -- ej: "Almacén A", "Almacén B"
    direccion           VARCHAR(250),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 2. RRHH (solo cargos, se necesita antes de terceros.empleados)
-- =====================================================================

CREATE TABLE rrhh.cargos (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(80) UNIQUE NOT NULL,
    sueldo_referencial  NUMERIC(10,2)
);

-- =====================================================================
-- 3. TERCEROS
-- =====================================================================

CREATE TABLE terceros.personas (
    id                  BIGSERIAL PRIMARY KEY,
    tipo_documento      VARCHAR(10) ,
    numero_documento    VARCHAR(15),
    nombre_completo		VARCHAR(150) NOT NULL,
    razon_social        VARCHAR(200),
    nombre_comercial    VARCHAR(150),
    direccion           VARCHAR(250),
    distrito            VARCHAR(100),
    provincia           VARCHAR(100),
    departamento        VARCHAR(100),
    telefono            VARCHAR(20),
    email               VARCHAR(150),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (tipo_documento, numero_documento)
);

CREATE TABLE terceros.clientes (
    id                      BIGSERIAL PRIMARY KEY,
    persona_id              BIGINT NOT NULL UNIQUE REFERENCES terceros.personas(id),
    codigo_cliente          VARCHAR(20) UNIQUE,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE terceros.proveedores (
    id                  BIGSERIAL PRIMARY KEY,
    persona_id          BIGINT NOT NULL UNIQUE REFERENCES terceros.personas(id),
    categoria           VARCHAR(50),   -- materiales, combustible, repuestos, servicios
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE terceros.empleados (
    id                  BIGSERIAL PRIMARY KEY,
    persona_id          BIGINT NOT NULL UNIQUE REFERENCES terceros.personas(id),
    cargo_id            BIGINT REFERENCES rrhh.cargos(id),
    fecha_ingreso       DATE,
    fecha_cese          DATE,
    tipo_contrato       VARCHAR(30) CHECK (tipo_contrato IN ('planilla','recibo_honorarios','temporal')),
    sueldo_base         NUMERIC(10,2),
    cuenta_bancaria     VARCHAR(30),
    banco               VARCHAR(50),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 4. GENERAL (parte 2: depende de almacenes y/o empleados)
-- =====================================================================

CREATE TABLE general.series_comprobantes (		--no agregado--
    id                  BIGSERIAL PRIMARY KEY,
    almacen_id          BIGINT NOT NULL REFERENCES general.almacenes(id),
    tipo_comprobante    VARCHAR(20) NOT NULL CHECK (tipo_comprobante IN
                            ('factura','boleta','guia_remision','nota_credito','nota_debito')),
    serie               VARCHAR(4) NOT NULL,
    correlativo_actual  INTEGER NOT NULL DEFAULT 0,
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (almacen_id, tipo_comprobante, serie)
);

CREATE TABLE general.canteras (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    ubicacion           VARCHAR(250),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 5. SEGURIDAD (usuarios, roles) — antes de inventario por FK en kardex
-- =====================================================================

CREATE TABLE seguridad.usuarios (
    id                  BIGSERIAL PRIMARY KEY,
    empleado_id         BIGINT REFERENCES terceros.empleados(id),
	role_id 			BIGINT REFERENCES seguridad.roles(id),
    username            VARCHAR(50) UNIQUE NOT NULL,
    password_hash       VARCHAR(255) NOT NULL,
    email               VARCHAR(150),
    activo              BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso       TIMESTAMP,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
); 

CREATE TABLE seguridad.roles (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(50) UNIQUE NOT NULL,
    descripcion         VARCHAR(200)
);



-- =====================================================================
-- 6. INVENTARIO
-- =====================================================================

CREATE TABLE inventario.categorias_producto (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(80) UNIQUE NOT NULL,
    tipo                VARCHAR(30) CHECK (tipo IN ('materia_prima','producto_terminado','agregado','insumo','repuesto')),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE inventario.productos (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(30) UNIQUE NOT NULL,
    nombre                  VARCHAR(150) NOT NULL,
    categoria_id            BIGINT REFERENCES inventario.categorias_producto(id),
    unidad_medida_id        BIGINT NOT NULL REFERENCES general.unidades_medida(id),
    tipo                    VARCHAR(30) CHECK (tipo IN ('materia_prima','bloque','agregado','insumo','otro')),
    activo                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE inventario.stock_almacen (
    id                  BIGSERIAL PRIMARY KEY,
    almacen_id          BIGINT NOT NULL REFERENCES general.almacenes(id),
    producto_id         BIGINT NOT NULL REFERENCES inventario.productos(id),
    cantidad            NUMERIC(14,3) NOT NULL DEFAULT 0,
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (almacen_id, producto_id)
);

CREATE TABLE inventario.tipos_movimiento_inventario (
    id                  BIGSERIAL PRIMARY KEY,
    codigo               VARCHAR(20) UNIQUE NOT NULL,
    nombre               VARCHAR(80) NOT NULL,
    naturaleza           VARCHAR(10) NOT NULL CHECK (naturaleza IN ('entrada','salida'))
);

CREATE TABLE inventario.kardex_inventario (
    id                      BIGSERIAL PRIMARY KEY,
    almacen_id              BIGINT NOT NULL REFERENCES general.almacenes(id),
    producto_id             BIGINT NOT NULL REFERENCES inventario.productos(id),
    tipo_movimiento_id      BIGINT NOT NULL REFERENCES inventario.tipos_movimiento_inventario(id),
    fecha                   TIMESTAMP NOT NULL DEFAULT NOW(),
    cantidad                NUMERIC(14,3) NOT NULL,
    saldo_cantidad          NUMERIC(14,3),
    documento_referencia    VARCHAR(50),
    origen_tabla            VARCHAR(50) NOT NULL,
    origen_id               BIGINT NOT NULL,
    usuario_id              BIGINT REFERENCES seguridad.usuarios(id),
    observaciones           TEXT,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE inventario.transferencias_almacen (
    id                      BIGSERIAL PRIMARY KEY,
    almacen_origen_id       BIGINT NOT NULL REFERENCES general.almacenes(id),
    almacen_destino_id      BIGINT NOT NULL REFERENCES general.almacenes(id),
    fecha                   DATE NOT NULL DEFAULT CURRENT_DATE,
    estado                  VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                                CHECK (estado IN ('pendiente','en_transito','completada','anulada')),
    usuario_id              BIGINT REFERENCES seguridad.usuarios(id),
    observaciones           TEXT,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE inventario.transferencia_detalle (
    id                      BIGSERIAL PRIMARY KEY,
    transferencia_id        BIGINT NOT NULL REFERENCES inventario.transferencias_almacen(id),
    producto_id             BIGINT NOT NULL REFERENCES inventario.productos(id),
    cantidad                NUMERIC(14,3) NOT NULL
);

-- =====================================================================
-- 7. MAQUINARIA
-- =====================================================================

CREATE TABLE maquinaria.tipos_maquina (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(80) UNIQUE NOT NULL   -- excavadora, cargador frontal, volquete...
);

CREATE TABLE maquinaria.maquinas (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(30) UNIQUE NOT NULL,
    tipo_maquina_id         BIGINT NOT NULL REFERENCES maquinaria.tipos_maquina(id),
    marca                   VARCHAR(50),
    modelo                  VARCHAR(50),
    anio_fabricacion        INTEGER,
    placa                   VARCHAR(20),
    numero_serie            VARCHAR(50),
    horometro_actual        NUMERIC(10,2) DEFAULT 0,
    kilometraje_actual      NUMERIC(10,2) DEFAULT 0,
    estado                  VARCHAR(20) NOT NULL DEFAULT 'disponible'
                                CHECK (estado IN ('disponible','alquilada','mantenimiento','inactiva')),
    fecha_adquisicion       DATE,
    valor_adquisicion       NUMERIC(12,2),
    activo                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE maquinaria.contratos_alquiler (	--no agregado--
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(30) UNIQUE NOT NULL,
    cliente_id          BIGINT NOT NULL REFERENCES terceros.clientes(id),
    maquina_id          BIGINT NOT NULL REFERENCES maquinaria.maquinas(id),
    fecha_inicio        DATE NOT NULL,
    fecha_fin           DATE,
    tipo_tarifa         VARCHAR(20) NOT NULL CHECK (tipo_tarifa IN ('hora','dia','mes')),
    tarifa              NUMERIC(10,2) NOT NULL,
    lugar_trabajo       VARCHAR(250),
    estado              VARCHAR(20) NOT NULL DEFAULT 'activo'
                            CHECK (estado IN ('activo','finalizado','anulado')),
    observaciones       TEXT,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE maquinaria.alquiler_detalle (  --no agregado--
    id                  BIGSERIAL PRIMARY KEY,
    contrato_id         BIGINT NOT NULL REFERENCES maquinaria.contratos_alquiler(id),
    fecha               DATE NOT NULL,
    horas_trabajadas    NUMERIC(6,2),
    horometro_inicio    NUMERIC(10,2),
    horometro_fin       NUMERIC(10,2),
    importe             NUMERIC(10,2) NOT NULL,
    facturado           BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE maquinaria.mantenimientos_maquina (  --no agregado--
    id                              BIGSERIAL PRIMARY KEY,
    maquina_id                      BIGINT NOT NULL REFERENCES maquinaria.maquinas(id),
    tipo_mantenimiento              VARCHAR(20) NOT NULL CHECK (tipo_mantenimiento IN ('preventivo','correctivo')),
    fecha                           DATE NOT NULL,
    descripcion                     TEXT,
    costo                           NUMERIC(10,2),
    proveedor_id                    BIGINT REFERENCES terceros.proveedores(id),
    horometro_mantenimiento         NUMERIC(10,2),
    proximo_mantenimiento_horometro NUMERIC(10,2),
    created_at                      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE maquinaria.control_horometro (   --no agregado--
    id                  BIGSERIAL PRIMARY KEY,
    maquina_id          BIGINT NOT NULL REFERENCES maquinaria.maquinas(id),
    fecha               DATE NOT NULL DEFAULT CURRENT_DATE,
    horometro_inicio    NUMERIC(10,2),
    horometro_fin       NUMERIC(10,2),
    combustible_galones NUMERIC(8,2),
    operador_id         BIGINT REFERENCES terceros.empleados(id),
    observaciones       VARCHAR(250),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 8. PRODUCCION (bloques)
-- Modelo basado en eventos: no hay planificación previa, se registra
-- lo que efectivamente se produjo durante el día.
-- =====================================================================

CREATE TABLE produccion.registros_produccion (
    id                      BIGSERIAL PRIMARY KEY,
    almacen_id              BIGINT NOT NULL REFERENCES general.almacenes(id),   -- almacén que recibe lo producido
    fecha                   DATE ,
    responsable_id          BIGINT REFERENCES terceros.empleados(id),
    observaciones           TEXT,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE produccion.produccion_detalle (
    id                      BIGSERIAL PRIMARY KEY,
    registro_id             BIGINT NOT NULL REFERENCES produccion.registros_produccion(id),
    producto_id             BIGINT NOT NULL REFERENCES inventario.productos(id),   -- tipo de bloque producido
    cantidad_buena          INTEGER NOT NULL DEFAULT 0,
    cantidad_rechazada      INTEGER NOT NULL DEFAULT 0,
    motivo_rechazo          VARCHAR(200),
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE produccion.produccion_consumo (
    id                      BIGSERIAL PRIMARY KEY,
    produccion_detalle_id   BIGINT NOT NULL REFERENCES produccion.produccion_detalle(id),
    insumo_id               BIGINT NOT NULL REFERENCES inventario.productos(id),
    cantidad_consumida      NUMERIC(14,4) NOT NULL   -- consumo real (puede diferir de la receta por mermas)
  
);

-- =====================================================================
-- 9. EXTRACCION (canteras)
-- =====================================================================



CREATE TABLE extraccion.registros_extraccion (
    id                      BIGSERIAL PRIMARY KEY,
    cantera_id              BIGINT NOT NULL REFERENCES general.canteras(id),
    producto_id             BIGINT NOT NULL REFERENCES inventario.productos(id),  -- tipo de agregado
    almacen_destino_id      BIGINT NOT NULL REFERENCES general.almacenes(id),
    operador_id             BIGINT REFERENCES terceros.empleados(id),
    maquina_id              BIGINT REFERENCES maquinaria.maquinas(id),
    fecha                   DATE NOT NULL DEFAULT CURRENT_DATE,
    cantidad_extraida       NUMERIC(14,3) NOT NULL,
    unidad_medida_id        BIGINT NOT NULL REFERENCES general.unidades_medida(id),
    observaciones           TEXT,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 10. COMERCIAL (ventas y compras)
-- =====================================================================

CREATE TABLE comercial.ventas (
    id                  BIGSERIAL PRIMARY KEY,
    cliente_id          BIGINT NOT NULL REFERENCES terceros.clientes(id),
    almacen_id          BIGINT NOT NULL REFERENCES general.almacenes(id),
    tipo_venta          VARCHAR(20) NOT NULL CHECK (tipo_venta IN ('bloques','agregados','alquiler_maquinaria','mixto')),
    fecha               DATE NOT NULL DEFAULT CURRENT_DATE,
    forma_pago          VARCHAR(20) NOT NULL CHECK (forma_pago IN ('contado','credito','yape', 'bcp')),
    moneda              VARCHAR(3) NOT NULL DEFAULT 'PEN',
    subtotal            NUMERIC(12,2) NOT NULL DEFAULT 0,
    igv                 NUMERIC(12,2) NOT NULL DEFAULT 0,
    total               NUMERIC(12,2) NOT NULL DEFAULT 0,
    estado              VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                            CHECK (estado IN ('pendiente','pagada','anulada')),
    vendedor_id         BIGINT REFERENCES terceros.empleados(id),
    observaciones       TEXT,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE comercial.venta_detalle (
    id                      BIGSERIAL PRIMARY KEY,
    venta_id                BIGINT NOT NULL REFERENCES comercial.ventas(id),
    producto_id              BIGINT REFERENCES inventario.productos(id),          -- bloques / agregados
	maquinaria_id 		BIGINT NOT NULL REFERENCES maquinaria.maquinas(id),
    alquiler_detalle_id      BIGINT,-- REFERENCES --maquinaria.alquiler_detalle(id),--  
    descripcion               VARCHAR(200),
    cantidad                  NUMERIC(12,3),
    precio_unitario           NUMERIC(10,2),
    subtotal                  NUMERIC(12,2)
);

CREATE TABLE comercial.comprobantes_venta (		--no agregado--
    id                  BIGSERIAL PRIMARY KEY,
    venta_id             BIGINT NOT NULL UNIQUE REFERENCES comercial.ventas(id),
    serie_id             BIGINT NOT NULL REFERENCES general.series_comprobantes(id),
    tipo_comprobante     VARCHAR(20) NOT NULL,
    serie                VARCHAR(4) NOT NULL,
    correlativo          INTEGER NOT NULL,
    fecha_emision        DATE NOT NULL DEFAULT CURRENT_DATE,
    estado_sunat         VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                            CHECK (estado_sunat IN ('pendiente','aceptado','rechazado','anulado')),
    hash_cpe              VARCHAR(100),
    xml_path              VARCHAR(250),
    pdf_path               VARCHAR(250),
    created_at             TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE comercial.guias_remision (				--NO AGREGADO--
    id                  BIGSERIAL PRIMARY KEY,
    venta_id             BIGINT REFERENCES comercial.ventas(id),
    serie                VARCHAR(4) NOT NULL,
    correlativo          INTEGER NOT NULL,
    fecha_emision        DATE NOT NULL DEFAULT CURRENT_DATE,
    punto_partida         VARCHAR(250),
    punto_llegada         VARCHAR(250),
    placa_vehiculo        VARCHAR(20),
    conductor_id          BIGINT REFERENCES terceros.empleados(id),
    peso_total             NUMERIC(10,2),
    estado                 VARCHAR(20) NOT NULL DEFAULT 'emitida' CHECK (estado IN ('emitida','anulada')),
    created_at              TIMESTAMP NOT NULL DEFAULT NOW()
);


CREATE TABLE comercial.compras (
    id                  BIGSERIAL PRIMARY KEY,
    codigo              VARCHAR(30) UNIQUE NOT NULL,
    proveedor_id         BIGINT NOT NULL REFERENCES terceros.proveedores(id),
    almacen_destino_id   BIGINT NOT NULL REFERENCES general.almacenes(id),
	comprador_id 		 BIGINT NOT NULL REFERENCES terceros.empleados(id),
    fecha                DATE NOT NULL DEFAULT CURRENT_DATE,
    tipo_documento        VARCHAR(20),
    serie_documento       VARCHAR(10),
    numero_documento      VARCHAR(20),
    forma_pago            VARCHAR(20) NOT NULL CHECK (forma_pago IN ('contado','credito')),
    subtotal              NUMERIC(12,2) NOT NULL DEFAULT 0,
    igv                    NUMERIC(12,2) NOT NULL DEFAULT 0,
    total                  NUMERIC(12,2) NOT NULL DEFAULT 0,
    estado                 VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                            CHECK (estado IN ('pendiente','recibida','anulada')),
    created_at             TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE comercial.compra_detalle (
    id                  BIGSERIAL PRIMARY KEY,
    compra_id            BIGINT NOT NULL REFERENCES comercial.compras(id),
    producto_id           BIGINT NOT NULL REFERENCES inventario.productos(id),
    cantidad              NUMERIC(14,3) NOT NULL,
    costo_unitario        NUMERIC(10,4) NOT NULL,
    subtotal              NUMERIC(12,2) NOT NULL
);

-- =====================================================================
-- 11. FINANZAS
-- =====================================================================
drop table finanzas.cuentas_bancarias

CREATE TABLE finanzas.cuentas_financieras (
    id              BIGSERIAL PRIMARY KEY,
    tipo            VARCHAR(10) NOT NULL CHECK (tipo IN ('banco','caja')),
    nombre          VARCHAR(100) NOT NULL,          -- "BCP Cuenta Corriente", "Caja Almacén A"
    almacen_id      BIGINT REFERENCES general.almacenes(id),  -- para 'caja': en qué almacén está físicamente
    banco           VARCHAR(50),                      -- solo aplica si tipo = 'banco'
    numero_cuenta   VARCHAR(30),                       -- solo aplica si tipo = 'banco'
    moneda          VARCHAR(3) NOT NULL DEFAULT 'PEN',
    saldo_actual    NUMERIC(12,2) NOT NULL DEFAULT 0,
    activo          BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE finanzas.categorias_gasto (
    id                  BIGSERIAL PRIMARY KEY,
    nombre               VARCHAR(100) UNIQUE NOT NULL,
    tipo                 VARCHAR(30) CHECK (tipo IN ('produccion','extraccion','administrativo','maquinaria','otro'))
);

CREATE TABLE finanzas.gastos (
    id                  BIGSERIAL PRIMARY KEY,
    categoria_gasto_id    BIGINT NOT NULL REFERENCES finanzas.categorias_gasto(id),
	registrado_por_id		BIGINT NOT NULL REFERENCES terceros.empleados(id),
    proveedor_id          BIGINT REFERENCES terceros.proveedores(id),
    almacen_id             BIGINT NOT NULL REFERENCES general.almacenes(id),
    fecha                  DATE NOT NULL DEFAULT CURRENT_DATE,
    tipo_documento          VARCHAR(20),
    numero_documento        VARCHAR(20),
    monto_total             NUMERIC(12,2) NOT NULL,
    forma_pago               VARCHAR(20) NOT NULL CHECK (forma_pago IN ('contado','credito')),
    estado                   VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                                CHECK (estado IN ('pendiente','pagado','anulado')),
    observaciones             TEXT,
    created_at                TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                 TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE finanzas.gasto_detalle (
    id                  BIGSERIAL PRIMARY KEY,
    gasto_id             BIGINT NOT NULL REFERENCES finanzas.gastos(id),
    descripcion           VARCHAR(200),
    cantidad              NUMERIC(10,2) DEFAULT 1,
    monto                 NUMERIC(12,2) NOT NULL
);

CREATE TABLE finanzas.movimientos_caja_bancos (
    id                  BIGSERIAL PRIMARY KEY,
   cuenta_financiera_id   BIGINT NOT NULL REFERENCES finanzas.cuentas_financieras(id),
    almacen_id             BIGINT NOT NULL REFERENCES general.almacenes(id),
    tipo_movimiento         VARCHAR(10) NOT NULL CHECK (tipo_movimiento IN ('ingreso','egreso')),
    concepto                 VARCHAR(200),
    monto                     NUMERIC(12,2) NOT NULL,
    fecha                     DATE NOT NULL DEFAULT CURRENT_DATE,
    origen_tabla               VARCHAR(50),
    origen_id                   BIGINT,
    registrado_por_id                   BIGINT REFERENCES seguridad.usuarios(id),
    created_at                    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE finanzas.cuentas_por_cobrar (
    id                  BIGSERIAL PRIMARY KEY,
    venta_id             BIGINT NOT NULL REFERENCES comercial.ventas(id),
    monto_total           NUMERIC(12,2) NOT NULL,
    monto_pagado           NUMERIC(12,2) NOT NULL DEFAULT 0,
    fecha_vencimiento       DATE,
    estado                   VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                                CHECK (estado IN ('pendiente','parcial','pagado','vencido')),
    created_at                 TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE finanzas.cuentas_por_pagar (
    id                  BIGSERIAL PRIMARY KEY,
    compra_id             BIGINT REFERENCES comercial.compras(id),
    gasto_id               BIGINT REFERENCES finanzas.gastos(id),
    proveedor_id            BIGINT NOT NULL REFERENCES terceros.proveedores(id),
    monto_total              NUMERIC(12,2) NOT NULL,
    monto_pagado              NUMERIC(12,2) NOT NULL DEFAULT 0,
    fecha_vencimiento          DATE,
    estado                      VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                                CHECK (estado IN ('pendiente','parcial','pagado','vencido')),
    created_at                   TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =====================================================================
-- 12. RRHH (resto: planillas, adelantos, asistencia)
-- =====================================================================

CREATE TABLE rrhh.conceptos_planilla (
    id                  BIGSERIAL PRIMARY KEY,
    codigo               VARCHAR(20) UNIQUE NOT NULL,
    nombre                VARCHAR(100) NOT NULL,
    tipo                  VARCHAR(15) NOT NULL CHECK (tipo IN ('ingreso','descuento','aporte')),
    afecta_essalud         BOOLEAN NOT NULL DEFAULT FALSE,
    afecta_renta            BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE rrhh.planillas (
    id                  BIGSERIAL PRIMARY KEY,
    periodo              VARCHAR(7) NOT NULL,   -- formato YYYY-MM
    fecha_pago            DATE,
    almacen_id             BIGINT NOT NULL REFERENCES general.almacenes(id),
    estado                  VARCHAR(20) NOT NULL DEFAULT 'borrador'
                                CHECK (estado IN ('borrador','procesada','pagada','anulada')),
    total_ingresos            NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_descuentos           NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_neto                  NUMERIC(12,2) NOT NULL DEFAULT 0,
    created_at                    TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                     TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (periodo, almacen_id)
);

CREATE TABLE rrhh.planilla_detalle (
    id                  BIGSERIAL PRIMARY KEY,
    planilla_id           BIGINT NOT NULL REFERENCES rrhh.planillas(id),
    empleado_id            BIGINT NOT NULL REFERENCES terceros.empleados(id),
    sueldo_base              NUMERIC(10,2),
    total_ingresos            NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_descuentos           NUMERIC(10,2) NOT NULL DEFAULT 0,
    neto_pagar                  NUMERIC(10,2) NOT NULL DEFAULT 0,
    dias_trabajados               INTEGER,
    created_at                     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE rrhh.planilla_detalle_conceptos (
    id                  BIGSERIAL PRIMARY KEY,
    planilla_detalle_id   BIGINT NOT NULL REFERENCES rrhh.planilla_detalle(id),
    concepto_id            BIGINT NOT NULL REFERENCES rrhh.conceptos_planilla(id),
    monto                    NUMERIC(10,2) NOT NULL
);

CREATE TABLE rrhh.adelantos_sueldo (
    id                  BIGSERIAL PRIMARY KEY,
    empleado_id           BIGINT NOT NULL REFERENCES terceros.empleados(id),
    fecha                  DATE NOT NULL DEFAULT CURRENT_DATE,
    monto                   NUMERIC(10,2) NOT NULL,
    motivo                    VARCHAR(200),
    estado                     VARCHAR(20) NOT NULL DEFAULT 'pendiente'
                                CHECK (estado IN ('pendiente','descontado','anulado')),
    planilla_detalle_id          BIGINT REFERENCES rrhh.planilla_detalle(id),
    created_at                     TIMESTAMP NOT NULL DEFAULT NOW()
);



-- =====================================================================
-- FIN DEL SCRIPT
-- =====================================================================
