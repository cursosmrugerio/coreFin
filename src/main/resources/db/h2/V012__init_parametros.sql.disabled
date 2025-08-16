-- =====================================================================================
-- V006__init_parametros.sql
-- Core Financiero - Inicialización de Parámetros del Sistema
-- 
-- Propósito: Crear parámetros básicos del sistema incluyendo la fecha operativa
-- =====================================================================================

-- Insertar parámetro de fecha del sistema (equivalente a PKG_PROCESOS.dameFechaSistema)
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'SYSTEM', CURRENT_DATE, 'Fecha operativa del sistema financiero', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'SYSTEM', CURRENT_DATE, 'Fecha operativa del sistema financiero', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Insertar parámetro de modo de operación
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'MODO_FECHA', NULL, 'NORMAL', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'MODO_FECHA', NULL, 'NORMAL', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros de configuración de liquidación
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'T_DEFECTO', NULL, '0', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'T_DEFECTO', NULL, '0', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('001', '001', 'T_DIVISAS', NULL, '2', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'T_DIVISAS', NULL, '2', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros de límites operativos
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'LIMITE_DIAS', NULL, NULL, 30, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'LIMITE_DIAS', NULL, NULL, 30, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('001', '001', 'MAX_IMPORT', NULL, NULL, 999999999.99, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'MAX_IMPORT', NULL, NULL, 999999999.99, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros de configuración de horarios
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'HORA_INIC', NULL, '0900', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'HORA_INIC', NULL, '0900', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('001', '001', 'HORA_FIN', NULL, '1700', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'HORA_FIN', NULL, '1700', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros de configuración de divisa por defecto
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'DIVISA_DEF', NULL, 'MXN', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'DIVISA_DEF', NULL, 'MXN', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros de configuración de empresa
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    ('001', '001', 'NOM_EMP', NULL, 'Empresa Principal', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'NOM_EMP', NULL, 'Empresa Secundaria', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Parámetros específicos de fechas operativas (equivalente a marcadores de PKG_PROCESOS)
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, F_MEDIO, TX_MEDIO, NUM_MEDIO, B_ACTIVO, F_CREACION, F_ACTUALIZACION, CVE_USUARIO_ACTUALIZACION)
VALUES 
    -- Fecha del último cierre de mes
    ('001', '001', 'FM-1', DATEADD(DAY, -1, DATE_TRUNC('MONTH', CURRENT_DATE)), 'Último día del mes anterior', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'FM-1', DATEADD(DAY, -1, DATE_TRUNC('MONTH', CURRENT_DATE)), 'Último día del mes anterior', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    
    -- Primer día del mes actual
    ('001', '001', 'FM00', DATE_TRUNC('MONTH', CURRENT_DATE), 'Primer día del mes actual', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'FM00', DATE_TRUNC('MONTH', CURRENT_DATE), 'Primer día del mes actual', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    
    -- Primer día del próximo mes
    ('001', '001', 'FM01', DATE_TRUNC('MONTH', DATEADD(MONTH, 1, CURRENT_DATE)), 'Primer día del próximo mes', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'FM01', DATE_TRUNC('MONTH', DATEADD(MONTH, 1, CURRENT_DATE)), 'Primer día del próximo mes', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    
    -- Día anterior
    ('001', '001', 'AYER', DATEADD(DAY, -1, CURRENT_DATE), 'Día anterior al actual', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT'),
    ('002', '001', 'AYER', DATEADD(DAY, -1, CURRENT_DATE), 'Día anterior al actual', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM_INIT');

-- Comentarios sobre el uso de los parámetros
COMMENT ON TABLE PFIN_PARAMETRO IS 'Parámetros del sistema financiero, incluyendo fecha operativa (SYSTEM)';

-- Log de inicialización
-- Estos comentarios pueden ser útiles para depuración
/*
Parámetros clave inicializados:
- SYSTEM: Fecha operativa del sistema (equivalente a PKG_PROCESOS.dameFechaSistema)
- MODO_FECHA: Modo de operación (NORMAL/MANTENIMIENTO)
- T_DEFECTO: Días de liquidación por defecto (T+0)
- T_DIVISAS: Días de liquidación para divisas (T+2)
- LIMITE_DIAS: Límite de días hacia atrás para operaciones (30 días)
- MAX_IMPORT: Importe máximo por operación
- HORA_INIC/HORA_FIN: Horario operativo del sistema
- DIVISA_DEF: Divisa por defecto (MXN)
- FM-1, FM00, FM01, AYER: Marcadores de fechas especiales
*/