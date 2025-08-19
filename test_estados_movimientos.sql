-- =====================================================================================
-- Datos adicionales de prueba para Estados de Movimientos
-- Inserta movimientos en diferentes estados (PV, PR, CA) para demostrar el flujo completo
-- =====================================================================================

-- Insertar algunos movimientos en estado PV (Procesado Virtual)
INSERT INTO PFIN_MOVIMIENTO VALUES (
    '001', '001', 1, -- PK
    100001, NULL, 'MXN', -- Cuentas y divisa
    DATE '2025-08-10', DATE '2025-08-12', DATE '2025-08-10', -- Fechas
    'PAGO_CLIENTE', 'NORMAL', 'TRANSFERENCIA', -- Operación
    8000.00, 0, 1, 2001, -- Importes y referencias
    'Pago de cliente procesado virtualmente', 'TRANSF-8000', NULL, NULL, -- Notas
    'OPERADOR01', NULL, 'PV', NULL, -- Usuario y estado
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, -- Timestamps
    '192.168.1.101', 'operador01', 'WS01' -- Log info
);

-- Detalle del movimiento PV
INSERT INTO PFIN_MOVIMIENTO_DET VALUES (
    '001', '001', 1, 'CAPITAL', -- PK y concepto
    8000.00, 'Capital del pago', -- Importe
    100.00, 8000.00, 100001, -- Porcentajes y cuenta
    NULL, NULL, -- Saldos (se calculan al confirmar)
    DATE '2025-08-10', 'OPERADOR01' -- Aplicación
);

-- Insertar un movimiento en estado PR (Procesado Real)
INSERT INTO PFIN_MOVIMIENTO VALUES (
    '001', '001', 2, -- PK
    100002, NULL, 'MXN', -- Cuentas y divisa
    DATE '2025-08-08', DATE '2025-08-09', DATE '2025-08-08', -- Fechas
    'FACTURA_VENTA', 'NORMAL', 'SISTEMA', -- Operación
    11600.00, 0, 1, 3001, -- Importes y referencias
    'Factura procesada y aplicada a saldos', 'FAC-11600', NULL, NULL, -- Notas
    'FACTURADOR', NULL, 'PR', NULL, -- Usuario y estado
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, -- Timestamps
    '192.168.1.20', 'facturador', 'FACT01' -- Log info
);

-- Detalles del movimiento PR
INSERT INTO PFIN_MOVIMIENTO_DET VALUES (
    '001', '001', 2, 'SUBTOTAL', -- PK y concepto
    10000.00, 'Subtotal de productos', -- Importe
    86.21, 11600.00, 100002, -- Porcentajes y cuenta
    -5000.00, -15000.00, -- Saldos actualizados
    DATE '2025-08-08', 'FACTURADOR' -- Aplicación
);

INSERT INTO PFIN_MOVIMIENTO_DET VALUES (
    '001', '001', 2, 'IVA', -- PK y concepto
    1600.00, 'IVA 16% sobre subtotal', -- Importe
    13.79, 10000.00, 100002, -- Porcentajes y cuenta
    -5000.00, -15000.00, -- Saldos actualizados  
    DATE '2025-08-08', 'FACTURADOR' -- Aplicación
);

-- Insertar un movimiento en estado CA (Cancelado)
INSERT INTO PFIN_MOVIMIENTO VALUES (
    '001', '001', 3, -- PK
    100003, NULL, 'MXN', -- Cuentas y divisa
    DATE '2025-08-07', DATE '2025-08-07', NULL, -- Fechas
    'INTERES_MORA', 'NORMAL', 'AUTOMATICO', -- Operación
    1200.00, 0, 1, 4001, -- Importes y referencias
    'Interés moratorio cancelado por error [CANCELADO: Error en cálculo]', 'MORA-1200-CANCEL', NULL, NULL, -- Notas
    'SUPERVISOR', 'SUPERVISOR', 'CA', NULL, -- Usuario y estado
    CURRENT_TIMESTAMP, NULL, -- Timestamps
    '192.168.1.30', 'supervisor', 'SUP01' -- Log info
);

-- Detalle del movimiento CA
INSERT INTO PFIN_MOVIMIENTO_DET VALUES (
    '001', '001', 3, 'MORA', -- PK y concepto
    1034.48, 'Intereses moratorios (cancelado)', -- Importe
    86.21, 1200.00, 100003, -- Porcentajes y cuenta
    NULL, NULL, -- Saldos (cancelado, no afecta)
    DATE '2025-08-07', 'SUPERVISOR' -- Aplicación
);

INSERT INTO PFIN_MOVIMIENTO_DET VALUES (
    '001', '001', 3, 'IVA_INTERES', -- PK y concepto
    165.52, 'IVA sobre mora (cancelado)', -- Importe
    13.79, 1034.48, 100003, -- Porcentajes y cuenta
    NULL, NULL, -- Saldos (cancelado, no afecta)
    DATE '2025-08-07', 'SUPERVISOR' -- Aplicación
);

-- Actualizar algunos pre-movimientos para que tengan estados diferentes
UPDATE PFIN_PRE_MOVIMIENTO SET SIT_PRE_MOVIMIENTO = 'PV', ID_MOVIMIENTO = 1 
WHERE CVE_GPO_EMPRESA = '001' AND CVE_EMPRESA = '001' AND ID_PRE_MOVIMIENTO = 1;

UPDATE PFIN_PRE_MOVIMIENTO SET SIT_PRE_MOVIMIENTO = 'PR', ID_MOVIMIENTO = 2 
WHERE CVE_GPO_EMPRESA = '001' AND CVE_EMPRESA = '001' AND ID_PRE_MOVIMIENTO = 2;

UPDATE PFIN_PRE_MOVIMIENTO SET SIT_PRE_MOVIMIENTO = 'CA'
WHERE CVE_GPO_EMPRESA = '001' AND CVE_EMPRESA = '001' AND ID_PRE_MOVIMIENTO = 4;

-- Verificar los datos insertados
-- SELECT 'Pre-movimientos por estado:' as info;
-- SELECT SIT_PRE_MOVIMIENTO, COUNT(*), SUM(IMP_NETO) FROM PFIN_PRE_MOVIMIENTO 
-- WHERE CVE_GPO_EMPRESA = '001' AND CVE_EMPRESA = '001' 
-- GROUP BY SIT_PRE_MOVIMIENTO;

-- SELECT 'Movimientos por estado:' as info;
-- SELECT SIT_MOVIMIENTO, COUNT(*), SUM(IMP_NETO) FROM PFIN_MOVIMIENTO 
-- WHERE CVE_GPO_EMPRESA = '001' AND CVE_EMPRESA = '001' 
-- GROUP BY SIT_MOVIMIENTO;