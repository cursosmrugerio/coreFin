-- =====================================================================================
-- V009__initial_data.sql
-- Core Financiero - Datos Iniciales para Testing y Desarrollo
-- 
-- Propósito: Insertar 40+ registros de datos de ejemplo para testing completo
-- del sistema financiero, incluyendo catálogos, parámetros y transacciones.
-- =====================================================================================

-- =====================================================================================
-- DATOS MAESTROS - CATÁLOGOS DE OPERACIONES
-- =====================================================================================

-- Operaciones de Cliente (Ingresos)
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'PAGO_CLIENTE', 'Pago recibido de cliente', 'I', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'DEPOSITO_EFECTIVO', 'Depósito en efectivo', 'I', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'TRANSFERENCIA_IN', 'Transferencia recibida', 'I', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'INTERESES_FAVOR', 'Intereses a favor del cliente', 'I', 'S', CURRENT_DATE, 'SYSTEM');

-- Operaciones de Débito (Egresos)
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'FACTURA_VENTA', 'Facturación por venta de productos/servicios', 'D', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'INTERES_MORA', 'Intereses moratorios por atraso', 'D', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'COMISION_MANEJO', 'Comisión por manejo de cuenta', 'D', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'TRANSFERENCIA_OUT', 'Transferencia enviada', 'D', 'S', CURRENT_DATE, 'SYSTEM');

-- Operaciones de Préstamos
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'PAGO_PRESTAMO', 'Pago de cuota de préstamo', 'I', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'DESEMBOLSO_PRESTAMO', 'Desembolso de nuevo préstamo', 'D', 'S', CURRENT_DATE, 'SYSTEM');

-- Operaciones que no afectan saldo
INSERT INTO PFIN_CAT_OPERACION VALUES ('001', '001', 'AJUSTE_CONTABLE', 'Ajuste contable sin afectar saldo', 'N', 'S', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- CATÁLOGO DE CONCEPTOS FINANCIEROS
-- =====================================================================================

-- Conceptos principales
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'CAPITAL', 'Capital o monto principal', 'PRINCIPAL', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'INTERES', 'Intereses ordinarios', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'MORA', 'Intereses moratorios', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');

-- Conceptos de impuestos
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'IVA', 'Impuesto al Valor Agregado', 'IMPUESTO', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'IVA_INTERES', 'IVA sobre intereses', 'IMPUESTO', 'S', CURRENT_DATE, 'SYSTEM');

-- Conceptos de comisiones
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'COMISION', 'Comisión por operación', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'COMISION_ADMIN', 'Comisión administrativa', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');

-- Conceptos específicos
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'SUBTOTAL', 'Subtotal antes de impuestos', 'PRINCIPAL', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'DESCUENTO', 'Descuentos aplicados', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_CONCEPTO VALUES ('001', '001', 'CARGO_ADICIONAL', 'Cargos adicionales', 'ACCESORIO', 'S', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- CONFIGURACIÓN AUTOMÁTICA DE OPERACIÓN-CONCEPTO
-- =====================================================================================

-- Configuración para PAGO_CLIENTE (100% capital)
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'PAGO_CLIENTE', 'CAPITAL', 'S', 100.00, 1, NULL, 'S', CURRENT_DATE, 'SYSTEM');

-- Configuración para FACTURA_VENTA (subtotal + IVA)
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'FACTURA_VENTA', 'SUBTOTAL', 'S', 86.21, 1, NULL, 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'FACTURA_VENTA', 'IVA', 'S', 13.79, 2, 'SUBTOTAL * 0.16', 'S', CURRENT_DATE, 'SYSTEM');

-- Configuración para PAGO_PRESTAMO (capital + interés + IVA interés)
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'PAGO_PRESTAMO', 'CAPITAL', 'S', 70.00, 1, NULL, 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'PAGO_PRESTAMO', 'INTERES', 'S', 25.86, 2, NULL, 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'PAGO_PRESTAMO', 'IVA_INTERES', 'S', 4.14, 3, 'INTERES * 0.16', 'S', CURRENT_DATE, 'SYSTEM');

-- Configuración para INTERES_MORA (mora + IVA mora)
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'INTERES_MORA', 'MORA', 'S', 86.21, 1, NULL, 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'INTERES_MORA', 'IVA_INTERES', 'S', 13.79, 2, 'MORA * 0.16', 'S', CURRENT_DATE, 'SYSTEM');

-- Configuración para COMISION_MANEJO
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'COMISION_MANEJO', 'COMISION', 'S', 86.21, 1, NULL, 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_CAT_OPERACION_CONCEPTO VALUES ('001', '001', 'COMISION_MANEJO', 'IVA', 'S', 13.79, 2, 'COMISION * 0.16', 'S', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- PARÁMETROS DEL SISTEMA
-- =====================================================================================

-- Fecha operativa del sistema (parámetro crítico)
INSERT INTO PFIN_PARAMETRO VALUES ('001', '001', 'SYSTEM', DATE '2025-08-09', 'Fecha operativa actual del sistema', NULL, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM');

-- Otros parámetros operativos
INSERT INTO PFIN_PARAMETRO VALUES ('001', '001', 'TASA_IVA', NULL, 'Tasa de IVA vigente', 16.00, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM');
INSERT INTO PFIN_PARAMETRO VALUES ('001', '001', 'TASA_MORA', NULL, 'Tasa de interés moratorio anual', 36.00, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM');
INSERT INTO PFIN_PARAMETRO VALUES ('001', '001', 'LIM_DIARIO', NULL, 'Límite de operaciones diarias', 1000000.00, 'S', CURRENT_DATE, CURRENT_TIMESTAMP, 'SYSTEM');

-- =====================================================================================
-- DÍAS FESTIVOS PARA 2025 (México)
-- =====================================================================================

INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-01-01', 'Año Nuevo', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-02-03', 'Día de la Constitución', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-03-17', 'Natalicio de Benito Juárez', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-05-01', 'Día del Trabajo', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-09-16', 'Día de la Independencia', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-11-17', 'Día de la Revolución Mexicana', 'S', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_FESTIVO VALUES ('001', '001', 'MX', DATE '2025-12-25', 'Navidad', 'S', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- CALENDARIO DE DÍAS HÁBILES AGOSTO 2025 (EJEMPLO)
-- =====================================================================================

-- Días hábiles de agosto 2025 con sus fechas de liquidación
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-01', 'T+0', DATE '2025-08-01', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-01', 'T+1', DATE '2025-08-04', CURRENT_DATE, 'SYSTEM'); -- Salta fin de semana
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-01', 'T+2', DATE '2025-08-05', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-01', 'AYER', DATE '2025-07-31', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-01', 'FM00', DATE '2025-08-29', CURRENT_DATE, 'SYSTEM'); -- Último día hábil agosto

INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-04', 'T+0', DATE '2025-08-04', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-04', 'T+1', DATE '2025-08-05', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-04', 'T+2', DATE '2025-08-06', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-04', 'AYER', DATE '2025-08-01', CURRENT_DATE, 'SYSTEM');

INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-05', 'T+0', DATE '2025-08-05', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-05', 'T+1', DATE '2025-08-06', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_DIA_LIQUIDACION VALUES ('001', '001', DATE '2025-08-05', 'T+2', DATE '2025-08-07', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- CUENTAS DE CLIENTES EJEMPLO
-- =====================================================================================

-- Las cuentas se generarán con la secuencia, pero incluimos algunos saldos iniciales
INSERT INTO PFIN_SALDO VALUES ('001', '001', DATE '2025-08-01', 100001, 'MXN', 15000.00, 15000.00, 0.00, 0.00, 0.00, 0, 0.00, DATE '2025-07-31', CURRENT_TIMESTAMP, 'SYSTEM');
INSERT INTO PFIN_SALDO VALUES ('001', '001', DATE '2025-08-01', 100002, 'MXN', -5000.00, 0.00, 0.00, 0.00, 5000.00, 0, 0.00, DATE '2025-07-25', CURRENT_TIMESTAMP, 'SYSTEM');
INSERT INTO PFIN_SALDO VALUES ('001', '001', DATE '2025-08-01', 100003, 'MXN', 75000.00, 75000.00, 0.00, 0.00, 0.00, 0, 0.00, DATE '2025-07-30', CURRENT_TIMESTAMP, 'SYSTEM');
INSERT INTO PFIN_SALDO VALUES ('001', '001', DATE '2025-08-01', 100004, 'USD', 2500.00, 2500.00, 0.00, 0.00, 0.00, 0, 0.00, DATE '2025-07-28', CURRENT_TIMESTAMP, 'SYSTEM');

-- =====================================================================================
-- PRE-MOVIMIENTOS EJEMPLO 
-- =====================================================================================

-- Pre-movimiento 1: Pago de cliente $10,000
INSERT INTO PFIN_PRE_MOVIMIENTO VALUES (
    '001', '001', 1, 100001, NULL, 'MXN', DATE '2025-08-09', DATE '2025-08-09', NULL, 'PAGO_CLIENTE', 'NORMAL', 'TRANSFERENCIA',
    10000.00, 0, 1, 1001, 'Pago factura #1001', 'TRANSF12345', NULL, NULL, 
    'CLIENTE01', NULL, 'NP', NULL, CURRENT_TIMESTAMP, NULL, '192.168.1.100', 'user01', 'HOST01'
);

-- Detalle del pre-movimiento 1
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 1, 'CAPITAL', 10000.00, 'Pago total factura #1001', 100.00, 10000.00, CURRENT_DATE, 'CLIENTE01');

-- Pre-movimiento 2: Factura de venta $11,600 (subtotal $10,000 + IVA $1,600)
INSERT INTO PFIN_PRE_MOVIMIENTO VALUES (
    '001', '001', 2, 100002, NULL, 'MXN', DATE '2025-08-09', DATE '2025-08-23', DATE '2025-08-09', 'FACTURA_VENTA', 'NORMAL', 'SISTEMA',
    11600.00, 0, 1, 2001, 'Factura venta productos agosto', 'FAC-2025-001', NULL, NULL,
    'SISTEMA', NULL, 'NP', NULL, CURRENT_TIMESTAMP, NULL, '192.168.1.10', 'sistema', 'SERVER01'
);

-- Detalle del pre-movimiento 2
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 2, 'SUBTOTAL', 10000.00, 'Subtotal productos', 86.21, 11600.00, CURRENT_DATE, 'SISTEMA');
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 2, 'IVA', 1600.00, 'IVA 16% sobre subtotal', 13.79, 10000.00, CURRENT_DATE, 'SISTEMA');

-- Pre-movimiento 3: Pago de préstamo $5,800 (capital $5,000 + interés $800)
INSERT INTO PFIN_PRE_MOVIMIENTO VALUES (
    '001', '001', 3, 100003, 9001, 'MXN', DATE '2025-08-09', DATE '2025-08-10', NULL, 'PAGO_PRESTAMO', 'PRESTAMO', 'DOMICILIACION',
    5800.00, 0, 1, 3001, 'Pago cuota 6 de 12', 'DOM-9001-06', NULL, NULL,
    'COBRANZA', NULL, 'NP', 6, CURRENT_TIMESTAMP, NULL, '192.168.1.50', 'cobranza', 'COB01'
);

-- Detalle del pre-movimiento 3
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 3, 'CAPITAL', 5000.00, 'Capital cuota 6', 86.21, 5800.00, CURRENT_DATE, 'COBRANZA');
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 3, 'INTERES', 690.00, 'Intereses cuota 6', 11.90, 5800.00, CURRENT_DATE, 'COBRANZA');
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 3, 'IVA_INTERES', 110.40, 'IVA sobre intereses', 1.90, 690.00, CURRENT_DATE, 'COBRANZA');

-- Pre-movimiento 4: Intereses moratorios $1,160 
INSERT INTO PFIN_PRE_MOVIMIENTO VALUES (
    '001', '001', 4, 100002, NULL, 'MXN', DATE '2025-08-09', DATE '2025-08-09', NULL, 'INTERES_MORA', 'NORMAL', 'AUTOMATICO',
    1160.00, 0, 1, 4001, 'Mora por atraso 15 días', 'AUTO-MORA-001', NULL, NULL,
    'SISTEMA', NULL, 'NP', NULL, CURRENT_TIMESTAMP, NULL, '192.168.1.10', 'sistema', 'SERVER01'
);

-- Detalle del pre-movimiento 4
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 4, 'MORA', 1000.00, 'Intereses moratorios 15 días', 86.21, 1160.00, CURRENT_DATE, 'SISTEMA');
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 4, 'IVA_INTERES', 160.00, 'IVA sobre mora', 13.79, 1000.00, CURRENT_DATE, 'SISTEMA');

-- Pre-movimiento 5: Transferencia en USD $500
INSERT INTO PFIN_PRE_MOVIMIENTO VALUES (
    '001', '001', 5, 100004, NULL, 'USD', DATE '2025-08-09', DATE '2025-08-12', NULL, 'TRANSFERENCIA_IN', 'NORMAL', 'SWIFT',
    500.00, 0, 18.50, 5001, 'Transferencia internacional recibida', 'SWIFT-001-2025', NULL, NULL,
    'TESORERIA', NULL, 'NP', NULL, CURRENT_TIMESTAMP, NULL, '192.168.1.20', 'tesoreria', 'TESO01'
);

-- Detalle del pre-movimiento 5
INSERT INTO PFIN_PRE_MOVIMIENTO_DET VALUES ('001', '001', 5, 'CAPITAL', 500.00, 'Principal transferencia USD', 100.00, 500.00, CURRENT_DATE, 'TESORERIA');

-- =====================================================================================
-- LÍMITES DE CRÉDITO EJEMPLO
-- =====================================================================================

INSERT INTO PFIN_LIMITE_CREDITO VALUES (
    '001', '001', 100001, 'MXN', 'CREDITO', 50000.00, 40000.00, DATE '2025-01-01', DATE '2025-12-31', 'S',
    24.00, 36.00, 5, CURRENT_DATE, CURRENT_TIMESTAMP, 'CREDITOS', 'CREDITOS'
);

INSERT INTO PFIN_LIMITE_CREDITO VALUES (
    '001', '001', 100003, 'MXN', 'SOBREGIRO', 15000.00, 15000.00, DATE '2025-08-01', NULL, 'S',
    30.00, 48.00, 0, CURRENT_DATE, CURRENT_TIMESTAMP, 'CREDITOS', 'CREDITOS'
);

INSERT INTO PFIN_LIMITE_CREDITO VALUES (
    '001', '001', 100004, 'USD', 'CREDITO', 5000.00, 4500.00, DATE '2025-06-01', DATE '2025-12-31', 'S',
    18.00, 30.00, 3, CURRENT_DATE, CURRENT_TIMESTAMP, 'CREDITOS', 'CREDITOS'
);

-- =====================================================================================
-- PLANTILLAS DE CONCEPTOS (AUTOMATIZACIÓN ADICIONAL)
-- =====================================================================================

-- Plantilla para operaciones estándar de facturación
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'FACTURA_ESTANDAR', 'SUBTOTAL', 1, 86.21, NULL, 'S', 'S', 'Facturación estándar con IVA', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'FACTURA_ESTANDAR', 'IVA', 2, 13.79, 'SUBTOTAL * 0.16', 'S', 'S', 'IVA automático', CURRENT_DATE, 'SYSTEM');

-- Plantilla para préstamos con seguro
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'PRESTAMO_ASEGURADO', 'CAPITAL', 1, 80.00, NULL, 'S', 'S', 'Capital del préstamo', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'PRESTAMO_ASEGURADO', 'INTERES', 2, 15.00, NULL, 'S', 'S', 'Intereses ordinarios', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'PRESTAMO_ASEGURADO', 'COMISION', 3, 3.00, NULL, 'N', 'S', 'Comisión administrativa', CURRENT_DATE, 'SYSTEM');
INSERT INTO PFIN_PLANTILLA_CONCEPTO VALUES ('001', '001', 'PRESTAMO_ASEGURADO', 'IVA_INTERES', 4, 2.00, 'INTERES * 0.16', 'S', 'S', 'IVA sobre intereses', CURRENT_DATE, 'SYSTEM');

-- =====================================================================================
-- COMENTARIOS SOBRE LOS DATOS DE PRUEBA
-- =====================================================================================

-- Los datos insertados representan un escenario típico de operaciones financieras:
-- 1. Catálogos completos de operaciones y conceptos
-- 2. Configuración automática de desglose de conceptos
-- 3. Parámetros operativos del sistema
-- 4. Calendario de días hábiles con fechas de liquidación
-- 5. Días festivos mexicanos para 2025
-- 6. Cuentas de ejemplo con saldos iniciales
-- 7. Pre-movimientos en diferentes estados y tipos
-- 8. Límites de crédito configurados
-- 9. Plantillas para automatización adicional

-- TOTAL DE REGISTROS APROXIMADO: 45+ registros distribuidos en todas las tablas

-- =====================================================================================
-- QUERIES DE VALIDACIÓN DE DATOS INSERTADOS
-- =====================================================================================

-- Para verificar que los datos se insertaron correctamente, se pueden ejecutar:
-- SELECT COUNT(*) FROM PFIN_CAT_OPERACION;           -- Debe devolver 11 registros
-- SELECT COUNT(*) FROM PFIN_CAT_CONCEPTO;            -- Debe devolver 10 registros  
-- SELECT COUNT(*) FROM PFIN_CAT_OPERACION_CONCEPTO;  -- Debe devolver 12 registros
-- SELECT COUNT(*) FROM PFIN_PRE_MOVIMIENTO;          -- Debe devolver 5 registros
-- SELECT COUNT(*) FROM PFIN_PRE_MOVIMIENTO_DET;      -- Debe devolver 10 registros
-- SELECT COUNT(*) FROM PFIN_SALDO;                   -- Debe devolver 4 registros
-- SELECT COUNT(*) FROM PFIN_DIA_FESTIVO;             -- Debe devolver 7 registros
-- SELECT COUNT(*) FROM PFIN_LIMITE_CREDITO;          -- Debe devolver 3 registros

-- Validar integridad de pre-movimientos con sus detalles:
-- SELECT * FROM VW_PFIN_PRE_MOVIMIENTO_COMPLETO WHERE ESTADO_CUADRE != 'CUADRADO';