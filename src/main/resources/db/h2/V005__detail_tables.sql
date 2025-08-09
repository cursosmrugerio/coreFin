-- =====================================================================================
-- V005__detail_tables.sql
-- Core Financiero - Tablas de Detalle (Conceptos de Transacciones)
-- 
-- Propósito: Crear las tablas que almacenan el desglose detallado de conceptos
-- para pre-movimientos y movimientos (capital, intereses, IVA, comisiones, etc.)
-- =====================================================================================

-- =====================================================================================
-- PFIN_PRE_MOVIMIENTO_DET - Conceptos de Pre-movimientos
-- =====================================================================================
-- Almacena el desglose detallado de conceptos que componen cada pre-movimiento.
-- Permite separar el monto total en conceptos específicos como capital, intereses, IVA, etc.

CREATE TABLE PFIN_PRE_MOVIMIENTO_DET (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    ID_PRE_MOVIMIENTO BIGINT NOT NULL,
    CVE_CONCEPTO VARCHAR(20) NOT NULL,
    IMP_CONCEPTO DECIMAL(15,2) NOT NULL,
    TX_NOTA VARCHAR(500),
    PORCENTAJE_APLICADO DECIMAL(5,2),
    BASE_CALCULO DECIMAL(15,2),
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_PRE_MOVIMIENTO_DET 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, CVE_CONCEPTO),
    
    CONSTRAINT CHK_PFIN_PRE_MOVIMIENTO_DET_IMP 
        CHECK (IMP_CONCEPTO != 0),
    
    CONSTRAINT CHK_PFIN_PRE_MOVIMIENTO_DET_PCT 
        CHECK (PORCENTAJE_APLICADO IS NULL OR (PORCENTAJE_APLICADO >= 0 AND PORCENTAJE_APLICADO <= 100)),
    
    CONSTRAINT CHK_PFIN_PRE_MOVIMIENTO_DET_BASE 
        CHECK (BASE_CALCULO IS NULL OR BASE_CALCULO >= 0)
);

-- Comentarios detallados sobre campos del detalle de pre-movimiento
COMMENT ON TABLE PFIN_PRE_MOVIMIENTO_DET IS 'Desglose de conceptos de pre-movimientos (capital, intereses, IVA, etc.)';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.ID_PRE_MOVIMIENTO IS 'Referencia al pre-movimiento padre';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.CVE_CONCEPTO IS 'Tipo de concepto (CAPITAL, INTERES, IVA, COMISION, etc.)';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.IMP_CONCEPTO IS 'Monto específico de este concepto';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.TX_NOTA IS 'Descripción específica del concepto';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.PORCENTAJE_APLICADO IS 'Porcentaje utilizado en el cálculo (para auditoría)';
COMMENT ON COLUMN PFIN_PRE_MOVIMIENTO_DET.BASE_CALCULO IS 'Base sobre la que se calculó el concepto (para auditoría)';

-- =====================================================================================
-- PFIN_MOVIMIENTO_DET - Conceptos de Movimientos Definitivos
-- =====================================================================================
-- Copia exacta de los conceptos del pre-movimiento cuando se procesa a movimiento.
-- Mantiene la trazabilidad completa del desglose original.

CREATE TABLE PFIN_MOVIMIENTO_DET (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    ID_MOVIMIENTO BIGINT NOT NULL,
    CVE_CONCEPTO VARCHAR(20) NOT NULL,
    IMP_CONCEPTO DECIMAL(15,2) NOT NULL,
    TX_NOTA VARCHAR(500),
    PORCENTAJE_APLICADO DECIMAL(5,2),
    BASE_CALCULO DECIMAL(15,2),
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_MOVIMIENTO_DET 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO, CVE_CONCEPTO),
    
    CONSTRAINT CHK_PFIN_MOVIMIENTO_DET_IMP 
        CHECK (IMP_CONCEPTO != 0),
    
    CONSTRAINT CHK_PFIN_MOVIMIENTO_DET_PCT 
        CHECK (PORCENTAJE_APLICADO IS NULL OR (PORCENTAJE_APLICADO >= 0 AND PORCENTAJE_APLICADO <= 100)),
    
    CONSTRAINT CHK_PFIN_MOVIMIENTO_DET_BASE 
        CHECK (BASE_CALCULO IS NULL OR BASE_CALCULO >= 0)
);

-- Comentarios detallados sobre campos del detalle de movimiento
COMMENT ON TABLE PFIN_MOVIMIENTO_DET IS 'Desglose de conceptos de movimientos definitivos (heredado del pre-movimiento)';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.ID_MOVIMIENTO IS 'Referencia al movimiento padre';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.CVE_CONCEPTO IS 'Tipo de concepto (heredado del pre-movimiento)';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.IMP_CONCEPTO IS 'Monto específico de este concepto';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.TX_NOTA IS 'Descripción específica del concepto';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.PORCENTAJE_APLICADO IS 'Porcentaje utilizado en el cálculo original';
COMMENT ON COLUMN PFIN_MOVIMIENTO_DET.BASE_CALCULO IS 'Base sobre la que se calculó el concepto';

-- =====================================================================================
-- TABLA AUXILIAR PARA PLANTILLAS DE CONCEPTOS (OPCIONAL)
-- =====================================================================================
-- Tabla auxiliar para almacenar plantillas de desglose por tipo de operación
-- Facilita la generación automática de conceptos

CREATE TABLE PFIN_PLANTILLA_CONCEPTO (
    CVE_GPO_EMPRESA VARCHAR(3) NOT NULL,
    CVE_EMPRESA VARCHAR(3) NOT NULL,
    CVE_PLANTILLA VARCHAR(20) NOT NULL,
    CVE_CONCEPTO VARCHAR(20) NOT NULL,
    ORDEN_CONCEPTO INTEGER NOT NULL,
    PORCENTAJE_DEFAULT DECIMAL(5,2),
    FORMULA_CALCULO VARCHAR(200),
    B_OBLIGATORIO VARCHAR(1) DEFAULT 'S' NOT NULL,
    B_ACTIVO VARCHAR(1) DEFAULT 'S' NOT NULL,
    DESC_PLANTILLA VARCHAR(255),
    F_CREACION DATE DEFAULT CURRENT_DATE,
    CVE_USUARIO_CREACION VARCHAR(20),
    
    CONSTRAINT PK_PFIN_PLANTILLA_CONCEPTO 
        PRIMARY KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PLANTILLA, CVE_CONCEPTO),
    
    CONSTRAINT CHK_PFIN_PLANTILLA_OBLIGATORIO 
        CHECK (B_OBLIGATORIO IN ('S', 'N')),
    
    CONSTRAINT CHK_PFIN_PLANTILLA_ACTIVO 
        CHECK (B_ACTIVO IN ('S', 'N')),
    
    CONSTRAINT CHK_PFIN_PLANTILLA_PCT 
        CHECK (PORCENTAJE_DEFAULT IS NULL OR (PORCENTAJE_DEFAULT >= 0 AND PORCENTAJE_DEFAULT <= 100)),
    
    CONSTRAINT CHK_PFIN_PLANTILLA_ORDEN 
        CHECK (ORDEN_CONCEPTO > 0)
);

-- Comentarios sobre la tabla de plantillas
COMMENT ON TABLE PFIN_PLANTILLA_CONCEPTO IS 'Plantillas para generar automáticamente conceptos por tipo de operación';
COMMENT ON COLUMN PFIN_PLANTILLA_CONCEPTO.CVE_PLANTILLA IS 'Código de la plantilla (puede coincidir con CVE_OPERACION)';
COMMENT ON COLUMN PFIN_PLANTILLA_CONCEPTO.ORDEN_CONCEPTO IS 'Orden de aplicación de conceptos';
COMMENT ON COLUMN PFIN_PLANTILLA_CONCEPTO.PORCENTAJE_DEFAULT IS 'Porcentaje por defecto del total';
COMMENT ON COLUMN PFIN_PLANTILLA_CONCEPTO.FORMULA_CALCULO IS 'Fórmula de cálculo (ej: SUBTOTAL * 0.16)';
COMMENT ON COLUMN PFIN_PLANTILLA_CONCEPTO.B_OBLIGATORIO IS 'S=Concepto obligatorio en la operación';

-- =====================================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CONSULTAS DE CONCEPTOS
-- =====================================================================================

-- Índices para consultas frecuentes de conceptos de pre-movimientos
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_DET_CONCEPTO 
    ON PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_DET_MONTO 
    ON PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, IMP_CONCEPTO, F_CREACION);

-- Índices para consultas frecuentes de conceptos de movimientos
CREATE INDEX IDX_PFIN_MOVIMIENTO_DET_CONCEPTO 
    ON PFIN_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

CREATE INDEX IDX_PFIN_MOVIMIENTO_DET_MONTO 
    ON PFIN_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, IMP_CONCEPTO, F_CREACION);

-- Índices para plantillas
CREATE INDEX IDX_PFIN_PLANTILLA_ACTIVO 
    ON PFIN_PLANTILLA_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PLANTILLA, B_ACTIVO);

CREATE INDEX IDX_PFIN_PLANTILLA_ORDEN 
    ON PFIN_PLANTILLA_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PLANTILLA, ORDEN_CONCEPTO);

-- Índices para reporting y análisis
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_DET_FECHA 
    ON PFIN_PRE_MOVIMIENTO_DET (F_CREACION, CVE_CONCEPTO);

CREATE INDEX IDX_PFIN_MOVIMIENTO_DET_FECHA 
    ON PFIN_MOVIMIENTO_DET (F_CREACION, CVE_CONCEPTO);

-- =====================================================================================
-- VISTAS PARA CONSULTAS FRECUENTES (OPCIONAL)
-- =====================================================================================

-- Vista que muestra el desglose completo de pre-movimientos con validación
CREATE VIEW VW_PFIN_PRE_MOVIMIENTO_COMPLETO AS
SELECT 
    pm.CVE_GPO_EMPRESA,
    pm.CVE_EMPRESA,
    pm.ID_PRE_MOVIMIENTO,
    pm.ID_CUENTA,
    pm.CVE_OPERACION,
    pm.IMP_NETO as TOTAL_PREMOVIMIENTO,
    pm.F_OPERACION,
    pm.F_LIQUIDACION,
    pm.SIT_PRE_MOVIMIENTO,
    COALESCE(det.SUMA_CONCEPTOS, 0) as SUMA_CONCEPTOS,
    CASE 
        WHEN pm.IMP_NETO = COALESCE(det.SUMA_CONCEPTOS, 0) THEN 'CUADRADO'
        WHEN det.SUMA_CONCEPTOS IS NULL THEN 'SIN_CONCEPTOS'
        ELSE 'DESCUADRADO'
    END as ESTADO_CUADRE,
    det.NUMERO_CONCEPTOS
FROM PFIN_PRE_MOVIMIENTO pm
LEFT JOIN (
    SELECT 
        CVE_GPO_EMPRESA,
        CVE_EMPRESA,
        ID_PRE_MOVIMIENTO,
        SUM(IMP_CONCEPTO) as SUMA_CONCEPTOS,
        COUNT(*) as NUMERO_CONCEPTOS
    FROM PFIN_PRE_MOVIMIENTO_DET 
    GROUP BY CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO
) det ON pm.CVE_GPO_EMPRESA = det.CVE_GPO_EMPRESA 
      AND pm.CVE_EMPRESA = det.CVE_EMPRESA 
      AND pm.ID_PRE_MOVIMIENTO = det.ID_PRE_MOVIMIENTO;

COMMENT ON VIEW VW_PFIN_PRE_MOVIMIENTO_COMPLETO IS 'Vista con validación de cuadre entre total y suma de conceptos';