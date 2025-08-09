-- =====================================================================================
-- V008__indexes.sql
-- Core Financiero - Índices Adicionales para Optimización
-- 
-- Propósito: Crear índices adicionales específicos para consultas frecuentes,
-- reportes y optimización de performance del sistema financiero.
-- =====================================================================================

-- =====================================================================================
-- ÍNDICES PARA CONSULTAS DE REPORTING Y ANALYTICS
-- =====================================================================================

-- Índice para reportes de movimientos por rango de fechas
CREATE INDEX IDX_PFIN_MOVIMIENTO_REPORTE_FECHAS 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_OPERACION, F_LIQUIDACION, SIT_MOVIMIENTO);

-- Índice para reportes de pre-movimientos por rango de fechas
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_REPORTE_FECHAS 
    ON PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_OPERACION, F_LIQUIDACION, SIT_PRE_MOVIMIENTO);

-- Índice para análisis de volúmenes por tipo de operación
CREATE INDEX IDX_PFIN_MOVIMIENTO_VOLUMEN_OPERACION 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, F_OPERACION, IMP_NETO);

-- Índice para análisis de conceptos más utilizados
CREATE INDEX IDX_PFIN_MOVIMIENTO_DET_ANALISIS 
    ON PFIN_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO, F_CREACION, IMP_CONCEPTO);

-- Índice para reportes de saldos por divisa
CREATE INDEX IDX_PFIN_SALDO_DIVISA_FECHA 
    ON PFIN_SALDO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_DIVISA, F_FOTO, SDO_EFECTIVO);

-- =====================================================================================
-- ÍNDICES PARA CONSULTAS DE RECONCILIACIÓN Y CONCILIACIÓN
-- =====================================================================================

-- Índice para conciliación bancaria (por referencia)
CREATE INDEX IDX_PFIN_MOVIMIENTO_REFERENCIA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, TX_REFERENCIA, F_LIQUIDACION);

-- Índice para conciliación por grupos de movimientos
CREATE INDEX IDX_PFIN_MOVIMIENTO_GRUPO_CONCILIACION 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_GRUPO, F_LIQUIDACION, SIT_MOVIMIENTO);

-- Índice para buscar movimientos por importe (detección de duplicados)
CREATE INDEX IDX_PFIN_MOVIMIENTO_IMPORTE_FECHA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, IMP_NETO, F_OPERACION, ID_CUENTA);

-- =====================================================================================
-- ÍNDICES PARA CONSULTAS DE CARTERA Y MORA
-- =====================================================================================

-- Índice especializado para cartera vencida
CREATE INDEX IDX_PFIN_SALDO_CARTERA_VENCIDA 
    ON PFIN_SALDO (CVE_GPO_EMPRESA, CVE_EMPRESA, SDO_VENCIDO, F_FOTO, ID_CUENTA);

-- Índice para análisis de antigüedad de saldos
CREATE INDEX IDX_PFIN_SALDO_ANTIGUEDAD 
    ON PFIN_SALDO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, F_ULTIMO_MOVIMIENTO, SDO_EFECTIVO);

-- Índice para movimientos de préstamos (análisis de mora)
CREATE INDEX IDX_PFIN_MOVIMIENTO_PRESTAMO_MORA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRESTAMO, F_LIQUIDACION, SIT_MOVIMIENTO);

-- =====================================================================================
-- ÍNDICES PARA CONSULTAS OPERATIVAS FRECUENTES
-- =====================================================================================

-- Índice para dashboard operativo (movimientos del día)
CREATE INDEX IDX_PFIN_MOVIMIENTO_DASHBOARD_HOY 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_OPERACION, SIT_MOVIMIENTO, FH_ACTIVACION);

-- Índice para cola de procesamiento (pre-movimientos pendientes)
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_COLA_PROCESO 
    ON PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, SIT_PRE_MOVIMIENTO, F_OPERACION, FH_REGISTRO);

-- Índice para consultas de liquidación del día
CREATE INDEX IDX_PFIN_MOVIMIENTO_LIQUIDACION_DIA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_LIQUIDACION, SIT_MOVIMIENTO, IMP_NETO);

-- Índice para consultas de movimientos por usuario (auditoría operativa)
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_USUARIO_DIA 
    ON PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_USUARIO, F_OPERACION, SIT_PRE_MOVIMIENTO);

-- =====================================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE CALENDARIO Y FECHAS
-- =====================================================================================

-- Índice para consultas frecuentes de días hábiles
CREATE INDEX IDX_PFIN_DIA_LIQUIDACION_CONSULTA 
    ON PFIN_DIA_LIQUIDACION (CVE_GPO_EMPRESA, CVE_EMPRESA, F_INFORMACION, CVE_LIQUIDACION, F_LIQUIDACION);

-- Índice para validación rápida de días festivos
CREATE INDEX IDX_PFIN_DIA_FESTIVO_VALIDACION 
    ON PFIN_DIA_FESTIVO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_DIA_FESTIVO, CVE_PAIS, B_ACTIVO);

-- Índice para búsquedas de fin de mes
CREATE INDEX IDX_PFIN_DIA_LIQUIDACION_FIN_MES 
    ON PFIN_DIA_LIQUIDACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_LIQUIDACION, F_LIQUIDACION);

-- =====================================================================================
-- ÍNDICES COMPUESTOS PARA CONSULTAS COMPLEJAS
-- =====================================================================================

-- Índice para análisis integral de movimientos por cuenta
CREATE INDEX IDX_PFIN_MOVIMIENTO_ANALISIS_INTEGRAL 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, F_OPERACION, CVE_OPERACION, SIT_MOVIMIENTO, IMP_NETO);

-- Índice para trazabilidad completa pre-movimiento -> movimiento
CREATE INDEX IDX_PFIN_TRAZABILIDAD_COMPLETA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, FH_REGISTRO, FH_ACTIVACION, SIT_MOVIMIENTO);

-- Índice para análisis de performance de procesamiento
CREATE INDEX IDX_PFIN_PERFORMANCE_PROCESAMIENTO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, FH_REGISTRO, FH_ACTIVACION);

-- =====================================================================================
-- ÍNDICES PARA INTEGRIDAD Y VALIDACIONES
-- =====================================================================================

-- Índice para validación de cuadre de conceptos (pre-movimientos)
CREATE INDEX IDX_PFIN_PRE_MOVIMIENTO_CUADRE 
    ON PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, IMP_CONCEPTO);

-- Índice para validación de cuadre de conceptos (movimientos)
CREATE INDEX IDX_PFIN_MOVIMIENTO_CUADRE 
    ON PFIN_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO, IMP_CONCEPTO);

-- Índice para detectar inconsistencias en saldos
CREATE INDEX IDX_PFIN_SALDO_CONSISTENCIA 
    ON PFIN_SALDO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, F_FOTO, FH_ACTUALIZACION);

-- =====================================================================================
-- ÍNDICES PARA BÚSQUEDAS DE TEXTO Y REFERENCIAS
-- =====================================================================================

-- Índice para búsquedas en notas de movimientos
CREATE INDEX IDX_PFIN_MOVIMIENTO_NOTA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, TX_NOTA);

-- Índice para búsquedas en referencias de movimientos  
CREATE INDEX IDX_PFIN_MOVIMIENTO_REF_BUSQUEDA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, TX_REFERENCIA, F_OPERACION);

-- =====================================================================================
-- ÍNDICES PARA OPTIMIZACIÓN DE LÍMITES DE CRÉDITO
-- =====================================================================================

-- Índice para consultas rápidas de límites vigentes
CREATE INDEX IDX_PFIN_LIMITE_VIGENTE 
    ON PFIN_LIMITE_CREDITO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, CVE_TIPO_LIMITE, F_VIGENCIA_DESDE, F_VIGENCIA_HASTA, B_ACTIVO);

-- Índice para alertas de límites próximos a vencer
CREATE INDEX IDX_PFIN_LIMITE_VENCIMIENTO 
    ON PFIN_LIMITE_CREDITO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_VIGENCIA_HASTA, B_ACTIVO);

-- =====================================================================================
-- ÍNDICES ESPECIALIZADOS PARA DIFERENTES TIPOS DE MERCADO
-- =====================================================================================

-- Índice especializado para movimientos de préstamos
CREATE INDEX IDX_PFIN_MOVIMIENTO_PRESTAMO_ESPECIALIZADO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MERCADO, ID_PRESTAMO, NUM_PAGO_AMORTIZACION, F_LIQUIDACION);

-- Índice especializado para inversiones
CREATE INDEX IDX_PFIN_MOVIMIENTO_INVERSION_ESPECIALIZADO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MERCADO, F_LIQUIDACION, IMP_NETO);

-- Índice especializado para derivados
CREATE INDEX IDX_PFIN_MOVIMIENTO_DERIVADO_ESPECIALIZADO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MERCADO, TIPO_CAMBIO, F_LIQUIDACION);

-- =====================================================================================
-- ÍNDICES PARA AUDITORÍA Y COMPLIANCE
-- =====================================================================================

-- Índice para auditoría de cambios en saldos
CREATE INDEX IDX_PFIN_SALDO_HIST_AUDITORIA 
    ON PFIN_SALDO_HISTORICO (CVE_GPO_EMPRESA, CVE_EMPRESA, FH_CAMBIO, CVE_USUARIO, TIPO_OPERACION);

-- Índice para rastreo de operaciones por IP
CREATE INDEX IDX_PFIN_MOVIMIENTO_IP_AUDITORIA 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, LOG_IP_ADDRESS, FH_ACTIVACION);

-- Índice para análisis de patrones de usuario
CREATE INDEX IDX_PFIN_MOVIMIENTO_PATRON_USUARIO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_USUARIO, LOG_HOST, FH_ACTIVACION);

-- =====================================================================================
-- ÍNDICES PARA MÉTRICAS Y KPIs
-- =====================================================================================

-- Índice para cálculo de volúmenes diarios
CREATE INDEX IDX_PFIN_METRICAS_VOLUMEN_DIARIO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_OPERACION, SIT_MOVIMIENTO, IMP_NETO, CVE_DIVISA);

-- Índice para métricas de tiempo de procesamiento
CREATE INDEX IDX_PFIN_METRICAS_TIEMPO_PROCESO 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, FH_REGISTRO, FH_ACTIVACION);

-- Índice para análisis de distribución por medio de operación
CREATE INDEX IDX_PFIN_METRICAS_MEDIO_OPERACION 
    ON PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_OPERACION, IMP_NETO);

-- =====================================================================================
-- ESTADÍSTICAS Y COMENTARIOS SOBRE ÍNDICES
-- =====================================================================================

-- Actualizar estadísticas para el optimizador de consultas H2
-- (En H2 se hace automáticamente, pero se puede forzar si es necesario)
-- ANALYZE TABLE nombre_tabla;

-- Comentarios sobre la estrategia de indexado
COMMENT ON INDEX IDX_PFIN_MOVIMIENTO_REPORTE_FECHAS IS 'Optimiza reportes por rangos de fechas';
COMMENT ON INDEX IDX_PFIN_SALDO_CARTERA_VENCIDA IS 'Optimiza consultas de cartera vencida';
COMMENT ON INDEX IDX_PFIN_PRE_MOVIMIENTO_COLA_PROCESO IS 'Optimiza cola de procesamiento de pre-movimientos';
COMMENT ON INDEX IDX_PFIN_MOVIMIENTO_ANALISIS_INTEGRAL IS 'Optimiza análisis completo de movimientos por cuenta';
COMMENT ON INDEX IDX_PFIN_PERFORMANCE_PROCESAMIENTO IS 'Métricas de performance de procesamiento';

-- =====================================================================================
-- NOTAS SOBRE MANTENIMIENTO DE ÍNDICES
-- =====================================================================================

-- Los siguientes índices deben monitorearse regularmente para performance:
-- 1. IDX_PFIN_MOVIMIENTO_REPORTE_FECHAS - Alto uso en reportes
-- 2. IDX_PFIN_PRE_MOVIMIENTO_COLA_PROCESO - Crítico para operación diaria  
-- 3. IDX_PFIN_SALDO_CUENTA_FECHA - Consultas muy frecuentes de saldos
-- 4. IDX_PFIN_MOVIMIENTO_ANALISIS_INTEGRAL - Consultas complejas de análisis
--
-- En producción considerar:
-- - Fragmentación de índices (H2 maneja automáticamente)
-- - Estadísticas de uso de índices para optimización
-- - Índices compuestos vs múltiples índices simples según patrones de consulta reales