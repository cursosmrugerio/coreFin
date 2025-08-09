-- =====================================================================================
-- V003__calendar_tables.sql
-- Core Financiero - Tablas de Calendario y Manejo de Fechas
-- 
-- Propósito: Crear las tablas que manejan el sistema de fechas, días hábiles,
-- fechas de liquidación y parámetros temporales del sistema financiero.
-- =====================================================================================

-- =====================================================================================
-- PFIN_DIA_LIQUIDACION - Calendario Operativo con Fechas de Liquidación
-- =====================================================================================
-- Almacena el calendario operativo completo con todas las fechas de liquidación
-- pre-calculadas (T+0, T+1, T+2, etc.) para optimizar las operaciones

CREATE TABLE PFIN_DIA_LIQUIDACION (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    F_INFORMACION DATE NOT NULL,
    CVE_LIQUIDACION VARCHAR(4) NOT NULL,
    F_LIQUIDACION DATE NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_DIA_LIQUIDACION 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, F_INFORMACION, CVE_LIQUIDACION),
    
    CONSTRAINT CHK_PFIN_DIA_LIQUIDACION_CVE 
        CHECK (CVE_LIQUIDACION IN ('T+0', 'T+1', 'T+2', 'T+3', 'T+4', 'T+5', 'AYER', 'FM-1', 'FM00', 'FM01')),
    
    CONSTRAINT CHK_PFIN_DIA_LIQUIDACION_FECHA 
        CHECK (F_LIQUIDACION >= F_INFORMACION OR CVE_LIQUIDACION IN ('AYER', 'FM-1'))
);

-- Comentarios sobre la tabla de días de liquidación
COMMENT ON TABLE PFIN_DIA_LIQUIDACION IS 'Calendario operativo con fechas de liquidación pre-calculadas';
COMMENT ON COLUMN PFIN_DIA_LIQUIDACION.F_INFORMACION IS 'Fecha base para consultar fechas de liquidación';
COMMENT ON COLUMN PFIN_DIA_LIQUIDACION.CVE_LIQUIDACION IS 'T+N: días hábiles, AYER: día anterior, FM: fin de mes';
COMMENT ON COLUMN PFIN_DIA_LIQUIDACION.F_LIQUIDACION IS 'Fecha efectiva de liquidación correspondiente';

-- =====================================================================================
-- PFIN_DIA_FESTIVO - Catálogo de Días Festivos
-- =====================================================================================
-- Define qué fechas son consideradas días festivos (no laborables)
-- para el cálculo automático de días hábiles

CREATE TABLE PFIN_DIA_FESTIVO (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_PAIS VARCHAR(2) NOT NULL,
    F_DIA_FESTIVO DATE NOT NULL,
    DESC_FESTIVIDAD VARCHAR(100),
    B_ACTIVO VARCHAR(1) DEFAULT 'S' NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_DIA_FESTIVO 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PAIS, F_DIA_FESTIVO),
    
    CONSTRAINT CHK_PFIN_DIA_FESTIVO_PAIS 
        CHECK (CVE_PAIS IN ('MX', 'US', 'CA', 'ES', 'AR', 'CO', 'PE', 'CL', 'EC')),
    
    CONSTRAINT CHK_PFIN_DIA_FESTIVO_ACTIVO 
        CHECK (B_ACTIVO IN ('S', 'N'))
);

-- Comentarios sobre la tabla de días festivos
COMMENT ON TABLE PFIN_DIA_FESTIVO IS 'Catálogo de días festivos por país para cálculo de días hábiles';
COMMENT ON COLUMN PFIN_DIA_FESTIVO.CVE_PAIS IS 'Código ISO del país (MX=México, US=Estados Unidos, etc.)';
COMMENT ON COLUMN PFIN_DIA_FESTIVO.DESC_FESTIVIDAD IS 'Descripción de la festividad';
COMMENT ON COLUMN PFIN_DIA_FESTIVO.B_ACTIVO IS 'S=Activo (se considera), N=Inactivo';

-- =====================================================================================
-- PFIN_PARAMETRO - Parámetros del Sistema
-- =====================================================================================
-- Almacena parámetros operativos del sistema, especialmente la fecha operativa
-- actual que es fundamental para todas las operaciones financieras

CREATE TABLE PFIN_PARAMETRO (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_MEDIO VARCHAR(10) NOT NULL,
    F_MEDIO DATE,
    TX_MEDIO VARCHAR(255),
    NUM_MEDIO DECIMAL(15,2),
    B_ACTIVO VARCHAR(1) DEFAULT 'S' NOT NULL,
    F_CREACION DATE DEFAULT CURRENT_DATE,
    F_ACTUALIZACION TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CVE_USUARIO_ACTUALIZACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_PARAMETRO 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO),
    
    CONSTRAINT CHK_PFIN_PARAMETRO_ACTIVO 
        CHECK (B_ACTIVO IN ('S', 'N'))
);

-- Comentarios sobre la tabla de parámetros
COMMENT ON TABLE PFIN_PARAMETRO IS 'Parámetros operativos del sistema financiero';
COMMENT ON COLUMN PFIN_PARAMETRO.CVE_MEDIO IS 'Código del parámetro (SYSTEM=fecha operativa, etc.)';
COMMENT ON COLUMN PFIN_PARAMETRO.F_MEDIO IS 'Valor de fecha del parámetro';
COMMENT ON COLUMN PFIN_PARAMETRO.TX_MEDIO IS 'Valor de texto del parámetro';
COMMENT ON COLUMN PFIN_PARAMETRO.NUM_MEDIO IS 'Valor numérico del parámetro';
COMMENT ON COLUMN PFIN_PARAMETRO.F_ACTUALIZACION IS 'Timestamp de la última actualización';

-- =====================================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CONSULTAS DE FECHAS
-- =====================================================================================

-- Índice para consultas de fechas de liquidación por fecha base
CREATE INDEX IDX_PFIN_DIA_LIQUIDACION_FECHA 
    ON PFIN_DIA_LIQUIDACION (CVE_GPO_EMPRESA, CVE_EMPRESA, F_INFORMACION);

-- Índice para consultas de liquidación por tipo específico
CREATE INDEX IDX_PFIN_DIA_LIQUIDACION_TIPO 
    ON PFIN_DIA_LIQUIDACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_LIQUIDACION, F_INFORMACION);

-- Índice para validación rápida de días festivos
CREATE INDEX IDX_PFIN_DIA_FESTIVO_FECHA 
    ON PFIN_DIA_FESTIVO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PAIS, F_DIA_FESTIVO, B_ACTIVO);

-- Índice para consultas frecuentes de parámetros del sistema
CREATE INDEX IDX_PFIN_PARAMETRO_MEDIO 
    ON PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, B_ACTIVO);

-- Índice para consultas por fecha de actualización de parámetros
CREATE INDEX IDX_PFIN_PARAMETRO_ACTUALIZACION 
    ON PFIN_PARAMETRO (F_ACTUALIZACION, CVE_MEDIO);