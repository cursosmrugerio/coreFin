-- =====================================================================================
-- V002__catalog_tables.sql
-- Core Financiero - Tablas de Catálogos y Configuración
-- 
-- Propósito: Crear las tablas que definen los tipos de operaciones, conceptos
-- y sus relaciones para la configuración del sistema financiero.
-- =====================================================================================

-- =====================================================================================
-- PFIN_CAT_OPERACION - Catálogo de Tipos de Operación
-- =====================================================================================
-- Define los tipos de operaciones financieras permitidas en el sistema
-- Ejemplo: PAGO_CLIENTE, FACTURA_VENTA, INTERES_MORA, etc.

CREATE TABLE PFIN_CAT_OPERACION (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_OPERACION VARCHAR(20) NOT NULL,
    DESC_OPERACION VARCHAR(255),
    CVE_AFECTA_SALDO VARCHAR(1) NOT NULL,
    B_ACTIVA VARCHAR(1) DEFAULT 'S' NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_CAT_OPERACION 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION),
    
    CONSTRAINT CHK_PFIN_CAT_OPERACION_SALDO 
        CHECK (CVE_AFECTA_SALDO IN ('I', 'D', 'N')),
    
    CONSTRAINT CHK_PFIN_CAT_OPERACION_ACTIVA 
        CHECK (B_ACTIVA IN ('S', 'N'))
);

-- Comentarios sobre campos específicos
COMMENT ON TABLE PFIN_CAT_OPERACION IS 'Catálogo de tipos de operaciones financieras';
COMMENT ON COLUMN PFIN_CAT_OPERACION.CVE_AFECTA_SALDO IS 'I=Ingreso, D=Débito, N=No afecta saldo';
COMMENT ON COLUMN PFIN_CAT_OPERACION.B_ACTIVA IS 'S=Activa, N=Inactiva';

-- =====================================================================================
-- PFIN_CAT_CONCEPTO - Catálogo de Conceptos Financieros
-- =====================================================================================
-- Define los conceptos que pueden formar parte de una operación financiera
-- Ejemplo: CAPITAL, INTERES, IVA, COMISION, MORA, etc.

CREATE TABLE PFIN_CAT_CONCEPTO (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_CONCEPTO VARCHAR(20) NOT NULL,
    DESC_CONCEPTO VARCHAR(255),
    CVE_TIPO_CONCEPTO VARCHAR(10),
    B_ACTIVO VARCHAR(1) DEFAULT 'S' NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_CAT_CONCEPTO 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO),
    
    CONSTRAINT CHK_PFIN_CAT_CONCEPTO_ACTIVO 
        CHECK (B_ACTIVO IN ('S', 'N'))
);

-- Comentarios sobre la tabla de conceptos
COMMENT ON TABLE PFIN_CAT_CONCEPTO IS 'Catálogo de conceptos financieros (capital, intereses, comisiones, etc.)';
COMMENT ON COLUMN PFIN_CAT_CONCEPTO.CVE_TIPO_CONCEPTO IS 'Tipo de concepto: PRINCIPAL, ACCESORIO, IMPUESTO, etc.';
COMMENT ON COLUMN PFIN_CAT_CONCEPTO.B_ACTIVO IS 'S=Activo, N=Inactivo';

-- =====================================================================================
-- PFIN_CAT_OPERACION_CONCEPTO - Relación Operaciones-Conceptos (AUTOMATIZACIÓN)
-- =====================================================================================
-- Define qué conceptos son válidos/obligatorios para cada tipo de operación
-- Permite la generación automática de conceptos con porcentajes y fórmulas

CREATE TABLE PFIN_CAT_OPERACION_CONCEPTO (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_OPERACION VARCHAR(20) NOT NULL,
    CVE_CONCEPTO VARCHAR(20) NOT NULL,
    B_OBLIGATORIO VARCHAR(1) DEFAULT 'N' NOT NULL,
    PORCENTAJE_DEFAULT DECIMAL(5,2),
    ORDEN_APLICACION INTEGER,
    FORMULA_CALCULO VARCHAR(100),
    B_ACTIVO VARCHAR(1) DEFAULT 'S' NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_CAT_OPERACION_CONCEPTO 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, CVE_CONCEPTO),
    
    CONSTRAINT CHK_PFIN_CAT_OP_CONCEPTO_OBLIG 
        CHECK (B_OBLIGATORIO IN ('S', 'N')),
    
    CONSTRAINT CHK_PFIN_CAT_OP_CONCEPTO_PCT 
        CHECK (PORCENTAJE_DEFAULT IS NULL OR (PORCENTAJE_DEFAULT >= 0 AND PORCENTAJE_DEFAULT <= 100)),
    
    CONSTRAINT CHK_PFIN_CAT_OP_CONCEPTO_ACTIVO 
        CHECK (B_ACTIVO IN ('S', 'N'))
);

-- Comentarios sobre la tabla de relación operación-concepto
COMMENT ON TABLE PFIN_CAT_OPERACION_CONCEPTO IS 'Relación entre operaciones y conceptos con reglas de cálculo automático';
COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.B_OBLIGATORIO IS 'S=Concepto obligatorio, N=Opcional';
COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.PORCENTAJE_DEFAULT IS 'Porcentaje por defecto del total de la operación';
COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.ORDEN_APLICACION IS 'Orden de aplicación para cálculos en cascada';
COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.FORMULA_CALCULO IS 'Fórmula de cálculo (ej: SUBTOTAL * 0.16 para IVA)';

-- =====================================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CONSULTAS
-- =====================================================================================

-- Índice para consultas frecuentes de operaciones activas
CREATE INDEX IDX_PFIN_CAT_OPERACION_ACTIVA 
    ON PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, B_ACTIVA);

-- Índice para consultas frecuentes de conceptos activos
CREATE INDEX IDX_PFIN_CAT_CONCEPTO_ACTIVO 
    ON PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, B_ACTIVO);

-- Índice para consultas de configuración operación-concepto
CREATE INDEX IDX_PFIN_CAT_OP_CONCEPTO_OP 
    ON PFIN_CAT_OPERACION_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, B_ACTIVO);

-- Índice para orden de aplicación de conceptos
CREATE INDEX IDX_PFIN_CAT_OP_CONCEPTO_ORDEN 
    ON PFIN_CAT_OPERACION_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, ORDEN_APLICACION);