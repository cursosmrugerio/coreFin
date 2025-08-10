-- Core Financiero - Datos de prueba iniciales
-- Creado para testing de funcionalidades básicas del sistema

-- ===============================================================================
-- CATÁLOGOS BÁSICOS
-- ===============================================================================

-- Catálogo de Operaciones
INSERT INTO PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, DESC_OPERACION, TIPO_OPERACION, B_ACTIVO, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    ('001', '001', 'DEPOSITO', 'Depósito de efectivo', 'I', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'RETIRO', 'Retiro de efectivo', 'D', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'TRANSFERENCIA_IN', 'Transferencia entrante', 'I', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'TRANSFERENCIA_OUT', 'Transferencia saliente', 'D', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'INTERES_DEPOSITO', 'Pago de interés por depósito', 'I', 'S', 'SYSTEM', CURRENT_TIMESTAMP);

-- Catálogo de Conceptos
INSERT INTO PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO, DESC_CONCEPTO, TIPO_CONCEPTO, B_ACTIVO, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    ('001', '001', 'CAPITAL', 'Capital principal', 'PRINCIPAL', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'INTERES', 'Interés ganado', 'ACCESORIO', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'COMISION', 'Comisión por transacción', 'ACCESORIO', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'IVA_COMISION', 'IVA sobre comisión', 'IMPUESTO', 'S', 'SYSTEM', CURRENT_TIMESTAMP);

-- Catálogo de Operación-Concepto (Configuración de conceptos por operación)
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION, CVE_CONCEPTO, PORCENTAJE, MONTO_FIJO, PRIORIDAD, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    ('001', '001', 'DEPOSITO', 'CAPITAL', 0, 0, 1, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'RETIRO', 'CAPITAL', 0, 0, 1, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'RETIRO', 'COMISION', 0.5, 0, 2, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'RETIRO', 'IVA_COMISION', 16, 0, 3, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'TRANSFERENCIA_IN', 'CAPITAL', 0, 0, 1, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'TRANSFERENCIA_OUT', 'CAPITAL', 0, 0, 1, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'TRANSFERENCIA_OUT', 'COMISION', 0, 10.00, 2, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 'INTERES_DEPOSITO', 'INTERES', 0, 0, 1, 'SYSTEM', CURRENT_TIMESTAMP);

-- ===============================================================================
-- PARÁMETROS DEL SISTEMA
-- ===============================================================================
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_PARAMETRO, TX_VALOR, TX_DESCRIPCION, SIT_PARAMETRO, FH_ACTUALIZACION)
VALUES 
    ('001', '001', 'TASA_INTERES_DEPOSITO', '0.05', 'Tasa de interés anual para depósitos', 'A', CURRENT_TIMESTAMP),
    ('001', '001', 'COMISION_RETIRO', '10.00', 'Comisión fija por retiro', 'A', CURRENT_TIMESTAMP),
    ('001', '001', 'COMISION_TRANSFERENCIA', '15.00', 'Comisión por transferencia', 'A', CURRENT_TIMESTAMP),
    ('001', '001', 'IVA_RATE', '0.16', 'Tasa de IVA aplicable', 'A', CURRENT_TIMESTAMP),
    ('001', '001', 'MAX_RETIRO_DIARIO', '50000.00', 'Límite máximo de retiro por día', 'A', CURRENT_TIMESTAMP);

-- ===============================================================================
-- CALENDARIO FINANCIERO (Días hábiles para 2025)
-- ===============================================================================

-- Enero 2025 - días hábiles
INSERT INTO PFIN_DIA_LIQUIDACION (CVE_GPO_EMPRESA, CVE_EMPRESA, FECHA, ES_HABIL, DIA_SEMANA, TIPO_DIA, HORA_INICIO, HORA_FIN, HORA_LIMITE, PERMITE_FUERA_HORARIO, ACTIVO, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    -- Primera semana de enero 2025
    ('001', '001', '2025-01-02', TRUE, 4, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Jueves
    ('001', '001', '2025-01-03', TRUE, 5, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Viernes
    ('001', '001', '2025-01-06', TRUE, 1, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Lunes
    ('001', '001', '2025-01-07', TRUE, 2, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Martes
    ('001', '001', '2025-01-08', TRUE, 3, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Miércoles
    ('001', '001', '2025-01-09', TRUE, 4, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP),  -- Jueves
    ('001', '001', '2025-01-10', TRUE, 5, 'N', '0900', '1700', '1630', FALSE, TRUE, 'SYSTEM', CURRENT_TIMESTAMP);  -- Viernes

-- Días festivos en México para 2025
INSERT INTO PFIN_DIA_FESTIVO (CVE_GPO_EMPRESA, CVE_EMPRESA, F_FESTIVO, DESC_FESTIVO, TIPO_FESTIVO, B_ACTIVO, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    ('001', '001', '2025-01-01', 'Año Nuevo', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-02-03', 'Día de la Constitución', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-03-17', 'Natalicio de Benito Juárez', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-05-01', 'Día del Trabajo', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-09-16', 'Día de la Independencia', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-11-17', 'Día de la Revolución', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', '2025-12-25', 'Navidad', 'F', 'S', 'SYSTEM', CURRENT_TIMESTAMP);

-- ===============================================================================
-- CUENTAS DE PRUEBA CON SALDOS INICIALES
-- ===============================================================================

-- Saldos iniciales para cuentas de prueba
INSERT INTO PFIN_SALDO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, CVE_DIVISA, CVE_CONCEPTO, SALDO_ANTERIOR, SALDO_ACTUAL, SALDO_BLOQUEADO, SALDO_DISPONIBLE, FH_ULT_MOV, CVE_USUARIO_ULT_MOV)
VALUES 
    -- Cuenta 1001: Cliente con buen saldo
    ('001', '001', 1001, 'MXN', 'CAPITAL', 0, 100000.00, 0, 100000.00, CURRENT_TIMESTAMP, 'SYSTEM'),
    ('001', '001', 1001, 'MXN', 'INTERES', 0, 1250.50, 0, 1250.50, CURRENT_TIMESTAMP, 'SYSTEM'),
    
    -- Cuenta 1002: Cliente con saldo moderado
    ('001', '001', 1002, 'MXN', 'CAPITAL', 0, 25000.00, 1000.00, 24000.00, CURRENT_TIMESTAMP, 'SYSTEM'),
    ('001', '001', 1002, 'MXN', 'INTERES', 0, 312.75, 0, 312.75, CURRENT_TIMESTAMP, 'SYSTEM'),
    
    -- Cuenta 1003: Cliente con saldo bajo
    ('001', '001', 1003, 'MXN', 'CAPITAL', 0, 5000.00, 500.00, 4500.00, CURRENT_TIMESTAMP, 'SYSTEM'),
    
    -- Cuenta 1004: Cuenta en dólares
    ('001', '001', 1004, 'USD', 'CAPITAL', 0, 2500.00, 0, 2500.00, CURRENT_TIMESTAMP, 'SYSTEM'),
    ('001', '001', 1004, 'USD', 'INTERES', 0, 31.25, 0, 31.25, CURRENT_TIMESTAMP, 'SYSTEM');

-- ===============================================================================
-- PRE-MOVIMIENTOS DE PRUEBA (Intenciones de transacción)
-- ===============================================================================

-- Pre-movimiento 1: Depósito pendiente de procesar
INSERT INTO PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, ID_CUENTA, CVE_OPERACION, CVE_DIVISA, IMP_NETO, F_OPERACION, F_APLICACION, F_LIQUIDACION, SIT_PRE_MOVIMIENTO, CVE_USUARIO, TX_REFERENCIA, TX_NOTA, FH_REGISTRO, CVE_MEDIO, CVE_MERCADO, PREC_OPERACION, TIPO_CAMBIO)
VALUES 
    ('001', '001', 1, 1001, 'DEPOSITO', 'MXN', 5000.00, '2025-01-10', '2025-01-10', '2025-01-10', 'NP', 'TEST_USER', 'DEP-001', 'Depósito en efectivo', CURRENT_TIMESTAMP, 'EFECTIVO', 'LOCAL', 0, 1.0000);

-- Pre-movimiento 2: Retiro pendiente de procesar
INSERT INTO PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, ID_CUENTA, CVE_OPERACION, CVE_DIVISA, IMP_NETO, F_OPERACION, F_APLICACION, F_LIQUIDACION, SIT_PRE_MOVIMIENTO, CVE_USUARIO, TX_REFERENCIA, TX_NOTA, FH_REGISTRO, CVE_MEDIO, CVE_MERCADO, PREC_OPERACION, TIPO_CAMBIO)
VALUES 
    ('001', '001', 2, 1002, 'RETIRO', 'MXN', -3000.00, '2025-01-10', '2025-01-10', '2025-01-10', 'NP', 'TEST_USER', 'RET-001', 'Retiro en cajero', CURRENT_TIMESTAMP, 'ATM', 'LOCAL', 0, 1.0000);

-- Pre-movimiento 3: Transferencia ya procesada virtualmente
INSERT INTO PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, ID_CUENTA, CVE_OPERACION, CVE_DIVISA, IMP_NETO, F_OPERACION, F_APLICACION, F_LIQUIDACION, SIT_PRE_MOVIMIENTO, CVE_USUARIO, TX_REFERENCIA, TX_NOTA, FH_REGISTRO, FH_ACTIVACION, CVE_MEDIO, CVE_MERCADO, PREC_OPERACION, TIPO_CAMBIO)
VALUES 
    ('001', '001', 3, 1003, 'TRANSFERENCIA_OUT', 'MXN', -1500.00, '2025-01-09', '2025-01-09', '2025-01-10', 'PV', 'TEST_USER', 'TRF-001', 'Transferencia a tercero', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SPEI', 'INTERBANCO', 0, 1.0000);

-- ===============================================================================
-- DETALLES DE PRE-MOVIMIENTOS (Conceptos específicos)
-- ===============================================================================

-- Detalles del Pre-movimiento 1 (Depósito)
INSERT INTO PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, CVE_CONCEPTO, IMP_CONCEPTO, PORCENTAJE, IMP_BASE_CALCULO, SALDO_ANTERIOR, SALDO_NUEVO, F_APLICACION, CVE_USUARIO_APLICACION)
VALUES 
    ('001', '001', 1, 'CAPITAL', 5000.00, NULL, NULL, 100000.00, 105000.00, '2025-01-10', 'TEST_USER');

-- Detalles del Pre-movimiento 2 (Retiro con comisiones)
INSERT INTO PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, CVE_CONCEPTO, IMP_CONCEPTO, PORCENTAJE, IMP_BASE_CALCULO, SALDO_ANTERIOR, SALDO_NUEVO, F_APLICACION, CVE_USUARIO_APLICACION)
VALUES 
    ('001', '001', 2, 'CAPITAL', -3000.00, NULL, NULL, 25000.00, 22000.00, '2025-01-10', 'TEST_USER'),
    ('001', '001', 2, 'COMISION', -15.00, 0.5, 3000.00, 0.00, -15.00, '2025-01-10', 'TEST_USER'),
    ('001', '001', 2, 'IVA_COMISION', -2.40, 16.0, 15.00, 0.00, -2.40, '2025-01-10', 'TEST_USER');

-- Detalles del Pre-movimiento 3 (Transferencia)
INSERT INTO PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, CVE_CONCEPTO, IMP_CONCEPTO, PORCENTAJE, IMP_BASE_CALCULO, SALDO_ANTERIOR, SALDO_NUEVO, F_APLICACION, CVE_USUARIO_APLICACION)
VALUES 
    ('001', '001', 3, 'CAPITAL', -1500.00, NULL, NULL, 5000.00, 3500.00, '2025-01-09', 'TEST_USER'),
    ('001', '001', 3, 'COMISION', -15.00, 0, 0, 0.00, -15.00, '2025-01-09', 'TEST_USER');

-- ===============================================================================
-- LÍMITES DE CRÉDITO
-- ===============================================================================

-- Límites para las cuentas de prueba
INSERT INTO PFIN_LIMITE_CREDITO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, CVE_DIVISA, LIMITE_CREDITO, LIMITE_DISPONIBLE, LIMITE_UTILIZADO, F_VIGENCIA_INICIO, F_VIGENCIA_FIN, ACTIVO, CVE_USUARIO_CREACION, FH_CREACION)
VALUES 
    ('001', '001', 1001, 'MXN', 10000.00, 10000.00, 0.00, '2025-01-01', '2025-12-31', TRUE, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 1002, 'MXN', 5000.00, 4000.00, 1000.00, '2025-01-01', '2025-12-31', TRUE, 'SYSTEM', CURRENT_TIMESTAMP),
    ('001', '001', 1004, 'USD', 500.00, 500.00, 0.00, '2025-01-01', '2025-12-31', TRUE, 'SYSTEM', CURRENT_TIMESTAMP);

-- ===============================================================================
-- MENSAJES DE CONFIRMACIÓN
-- ===============================================================================
-- Este script ha creado:
-- - 5 operaciones básicas (depósito, retiro, transferencias, interés)  
-- - 4 conceptos principales (capital, interés, comisión, IVA)
-- - 8 configuraciones de operación-concepto
-- - 5 parámetros del sistema
-- - 7 días hábiles de enero 2025
-- - 7 días festivos del año 2025
-- - 4 cuentas con saldos iniciales (3 en MXN, 1 en USD)
-- - 3 pre-movimientos de prueba con sus detalles
-- - 3 límites de crédito