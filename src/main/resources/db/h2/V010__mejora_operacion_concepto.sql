-- =====================================================================================
-- V010__mejora_operacion_concepto.sql
-- Core Financiero - Mejoras a la Relación Operación-Concepto
-- 
-- Propósito: Agregar campos faltantes para completar la funcionalidad de
-- generación automática de conceptos según documento mejora-relacion-operacion-concepto.md
-- =====================================================================================

-- =====================================================================================
-- AGREGAR CAMPOS FALTANTES A PFIN_CAT_OPERACION_CONCEPTO
-- =====================================================================================
-- NOTA: B_OBLIGATORIO, PORCENTAJE_DEFAULT, ORDEN_APLICACION y FORMULA_CALCULO ya existen en base

-- Campo para monto fijo (alternativa al porcentaje)
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
ADD COLUMN MONTO_FIJO DECIMAL(15,4);

-- Campo para indicar si se aplica automáticamente
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
ADD COLUMN B_AUTOMATICO VARCHAR(1) DEFAULT 'S' NOT NULL;

-- =====================================================================================
-- AGREGAR CONSTRAINTS PARA LOS NUEVOS CAMPOS
-- =====================================================================================
-- NOTA: CHK_PFIN_CAT_OP_CONCEPTO_OBLIG ya existe en base

-- Constraint para B_AUTOMATICO  
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
ADD CONSTRAINT CHK_PFIN_CAT_OP_CONCEPTO_AUTO 
CHECK (B_AUTOMATICO IN ('S', 'N'));

-- Constraint para validar que tiene porcentaje O monto fijo (no ambos)
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
ADD CONSTRAINT CHK_PFIN_CAT_OP_CONCEPTO_CALC 
CHECK (
    (PORCENTAJE_DEFAULT IS NOT NULL AND MONTO_FIJO IS NULL) OR
    (PORCENTAJE_DEFAULT IS NULL AND MONTO_FIJO IS NOT NULL) OR
    (PORCENTAJE_DEFAULT IS NULL AND MONTO_FIJO IS NULL)
);

-- =====================================================================================
-- RENOMBRAR COLUMNAS PARA CONSISTENCIA CON DOCUMENTO
-- =====================================================================================

-- Renombrar columnas para que coincidan con el documento
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
RENAME COLUMN PORCENTAJE_DEFAULT TO PORCENTAJE;

ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
RENAME COLUMN ORDEN_APLICACION TO ORDEN;

-- =====================================================================================
-- COMENTARIOS ACTUALIZADOS
-- =====================================================================================

COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.B_OBLIGATORIO IS 
'S=Concepto obligatorio (siempre se genera), N=Opcional';

COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.MONTO_FIJO IS 
'Monto fijo del concepto (alternativa al porcentaje)';

COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.B_AUTOMATICO IS 
'S=Se aplica automáticamente al crear operación, N=Solo manual';

COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.PORCENTAJE IS 
'Porcentaje del total de la operación que representa este concepto';

COMMENT ON COLUMN PFIN_CAT_OPERACION_CONCEPTO.ORDEN IS 
'Orden de aplicación para cálculos en cascada (1=primero)';

-- =====================================================================================
-- ACTUALIZAR REGISTROS EXISTENTES CON VALORES POR DEFECTO
-- =====================================================================================

-- Marcar todos los conceptos existentes como obligatorios y automáticos
UPDATE PFIN_CAT_OPERACION_CONCEPTO 
SET B_OBLIGATORIO = 'S', 
    B_AUTOMATICO = 'S'
WHERE B_OBLIGATORIO IS NULL OR B_AUTOMATICO IS NULL;

-- =====================================================================================
-- ÍNDICES ADICIONALES PARA OPTIMIZACIÓN
-- =====================================================================================

-- Índice para consultas de conceptos obligatorios
CREATE INDEX IDX_PFIN_CAT_OP_CONCEPTO_OBLIG 
    ON PFIN_CAT_OPERACION_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, B_OBLIGATORIO);

-- Índice para conceptos automáticos activos
CREATE INDEX IDX_PFIN_CAT_OP_CONCEPTO_AUTO 
    ON PFIN_CAT_OPERACION_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, B_AUTOMATICO, B_ACTIVO);

-- =====================================================================================
-- VALIDACIÓN DE DATOS ACTUALIZADOS
-- =====================================================================================

-- Verificar que todos los registros tienen los nuevos campos
-- (Esta query debería devolver 0 registros después de la migración)
-- SELECT COUNT(*) FROM PFIN_CAT_OPERACION_CONCEPTO 
-- WHERE B_OBLIGATORIO IS NULL OR B_AUTOMATICO IS NULL;

-- Verificar estructura actualizada
-- DESCRIBE PFIN_CAT_OPERACION_CONCEPTO;