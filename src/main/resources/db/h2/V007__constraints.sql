-- =====================================================================================
-- V007__constraints.sql
-- Core Financiero - Constraints y Foreign Keys
-- 
-- Propósito: Crear todas las relaciones de integridad referencial entre tablas
-- y constraints adicionales para mantener la consistencia de los datos.
-- =====================================================================================

-- =====================================================================================
-- FOREIGN KEYS - RELACIONES DE INTEGRIDAD REFERENCIAL
-- =====================================================================================

-- Relaciones desde PFIN_PRE_MOVIMIENTO
ALTER TABLE PFIN_PRE_MOVIMIENTO 
    ADD CONSTRAINT FK_PRE_MOV_OPERACION 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION) 
    REFERENCES PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION);

-- Relaciones desde PFIN_MOVIMIENTO
ALTER TABLE PFIN_MOVIMIENTO 
    ADD CONSTRAINT FK_MOV_OPERACION 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION) 
    REFERENCES PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION);

ALTER TABLE PFIN_MOVIMIENTO 
    ADD CONSTRAINT FK_MOV_PRE_MOVIMIENTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO) 
    REFERENCES PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO);

-- Relaciones desde PFIN_PRE_MOVIMIENTO_DET
ALTER TABLE PFIN_PRE_MOVIMIENTO_DET 
    ADD CONSTRAINT FK_PRE_MOV_DET_PRE_MOV 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO) 
    REFERENCES PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO);

ALTER TABLE PFIN_PRE_MOVIMIENTO_DET 
    ADD CONSTRAINT FK_PRE_MOV_DET_CONCEPTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO) 
    REFERENCES PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

-- Relaciones desde PFIN_MOVIMIENTO_DET
ALTER TABLE PFIN_MOVIMIENTO_DET 
    ADD CONSTRAINT FK_MOV_DET_MOVIMIENTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO) 
    REFERENCES PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO);

ALTER TABLE PFIN_MOVIMIENTO_DET 
    ADD CONSTRAINT FK_MOV_DET_CONCEPTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO) 
    REFERENCES PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

-- Relaciones desde PFIN_CAT_OPERACION_CONCEPTO
ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
    ADD CONSTRAINT FK_OP_CONCEPTO_OPERACION 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION) 
    REFERENCES PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_OPERACION);

ALTER TABLE PFIN_CAT_OPERACION_CONCEPTO 
    ADD CONSTRAINT FK_OP_CONCEPTO_CONCEPTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO) 
    REFERENCES PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

-- Relaciones desde PFIN_PLANTILLA_CONCEPTO
ALTER TABLE PFIN_PLANTILLA_CONCEPTO 
    ADD CONSTRAINT FK_PLANTILLA_CONCEPTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO) 
    REFERENCES PFIN_CAT_CONCEPTO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_CONCEPTO);

-- Relaciones desde PFIN_SALDO_HISTORICO
ALTER TABLE PFIN_SALDO_HISTORICO 
    ADD CONSTRAINT FK_SALDO_HIST_MOVIMIENTO 
    FOREIGN KEY (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO) 
    REFERENCES PFIN_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO);

-- =====================================================================================
-- TRIGGERS PARA INTEGRIDAD DE DATOS
-- =====================================================================================

-- TODO: Trigger para validar que la suma de conceptos = total del pre-movimiento
-- Se implementará en Phase 2 junto con las validaciones de negocio en Java
-- CREATE TRIGGER TRG_VALIDATE_PRE_MOV_TOTAL
--     AFTER INSERT, UPDATE, DELETE ON PFIN_PRE_MOVIMIENTO_DET
--     FOR EACH ROW
--     CALL 'com.financiero.core.database.ValidatePreMovimientoTotalTrigger';

-- =====================================================================================
-- FUNCIONES DE VALIDACIÓN (Simuladas con CHECK CONSTRAINTS adicionales)
-- =====================================================================================

-- Agregar constraint de validación de fechas más estricto
ALTER TABLE PFIN_PRE_MOVIMIENTO 
    ADD CONSTRAINT CHK_PRE_MOV_FECHA_COHERENTE 
    CHECK (
        CASE 
            WHEN CVE_MERCADO = 'PRESTAMO' THEN 1  -- Préstamos pueden tener fechas pasadas
            WHEN F_APLICACION IS NULL THEN 1      -- F_APLICACION opcional
            WHEN F_APLICACION >= F_OPERACION THEN 1  -- F_APLICACION >= F_OPERACION
            ELSE 0
        END = 1
    );

-- Validar que los importes en detalles sean coherentes con el signo del total
ALTER TABLE PFIN_PRE_MOVIMIENTO_DET 
    ADD CONSTRAINT CHK_PRE_MOV_DET_COHERENCIA_SIGNO 
    CHECK (
        -- El signo del concepto debe ser coherente con conceptos positivos/negativos típicos
        CASE 
            WHEN CVE_CONCEPTO IN ('CANCELACION', 'DEVOLUCION', 'DESCUENTO') THEN IMP_CONCEPTO <= 0
            WHEN CVE_CONCEPTO IN ('CAPITAL', 'INTERES', 'IVA', 'COMISION') THEN IMP_CONCEPTO != 0
            ELSE 1
        END = 1
    );

-- Validar coherencia en movimientos
ALTER TABLE PFIN_MOVIMIENTO 
    ADD CONSTRAINT CHK_MOV_FECHA_COHERENTE 
    CHECK (
        CASE 
            WHEN CVE_MERCADO = 'PRESTAMO' THEN 1
            WHEN F_APLICACION IS NULL THEN 1
            WHEN F_APLICACION >= F_OPERACION THEN 1
            ELSE 0
        END = 1
    );

-- =====================================================================================
-- CONSTRAINTS DE NEGOCIO ESPECÍFICOS
-- =====================================================================================

-- No se puede cancelar un pre-movimiento que ya está cancelado
ALTER TABLE PFIN_PRE_MOVIMIENTO 
    ADD CONSTRAINT CHK_PRE_MOV_CANCELACION 
    CHECK (
        CASE 
            WHEN SIT_PRE_MOVIMIENTO = 'CA' AND CVE_USUARIO_CANCELA IS NULL THEN 0
            WHEN SIT_PRE_MOVIMIENTO != 'CA' AND CVE_USUARIO_CANCELA IS NOT NULL THEN 0
            ELSE 1
        END = 1
    );

-- Un movimiento siempre debe tener fecha de activación si no está en estado NP
ALTER TABLE PFIN_MOVIMIENTO 
    ADD CONSTRAINT CHK_MOV_ACTIVACION 
    CHECK (
        CASE 
            WHEN SIT_MOVIMIENTO IN ('PV', 'PR', 'CA') AND FH_ACTIVACION IS NULL THEN 0
            ELSE 1
        END = 1
    );

-- Los límites de crédito deben tener límite disponible <= límite autorizado
ALTER TABLE PFIN_LIMITE_CREDITO 
    ADD CONSTRAINT CHK_LIMITE_DISPONIBLE_AUTORIZADO 
    CHECK (IMP_LIMITE_DISPONIBLE <= IMP_LIMITE_AUTORIZADO);

-- Validar que solo haya un límite activo del mismo tipo por cuenta y fecha
CREATE UNIQUE INDEX UQ_PFIN_LIMITE_ACTIVO 
    ON PFIN_LIMITE_CREDITO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_CUENTA, CVE_DIVISA, CVE_TIPO_LIMITE, B_ACTIVO, F_VIGENCIA_HASTA);

-- =====================================================================================
-- CONSTRAINTS PARA CONTROL DE ESTADOS (TRANSICIONES VÁLIDAS)
-- =====================================================================================

-- Tabla auxiliar para controlar transiciones de estado válidas
CREATE TABLE PFIN_TRANSICION_ESTADO (
    ESTADO_ORIGEN VARCHAR(2) NOT NULL,
    ESTADO_DESTINO VARCHAR(2) NOT NULL,
    B_PERMITIDA VARCHAR(1) DEFAULT 'S' NOT NULL,
    DESC_TRANSICION VARCHAR(100),
    
    CONSTRAINT PK_PFIN_TRANSICION_ESTADO 
        PRIMARY KEY (ESTADO_ORIGEN, ESTADO_DESTINO),
    
    CONSTRAINT CHK_TRANSICION_PERMITIDA 
        CHECK (B_PERMITIDA IN ('S', 'N'))
);

-- Datos para transiciones válidas de pre-movimientos
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('NP', 'PV', 'S', 'No Procesado a Procesado Virtual');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('NP', 'PR', 'S', 'No Procesado a Procesado Real (directo)');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PV', 'PR', 'S', 'Procesado Virtual a Procesado Real');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PV', 'CA', 'S', 'Procesado Virtual a Cancelado');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PR', 'CA', 'S', 'Procesado Real a Cancelado');
-- Transiciones NO permitidas
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('CA', 'NP', 'N', 'Cancelado NO puede volver a No Procesado');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('CA', 'PV', 'N', 'Cancelado NO puede volver a Procesado Virtual');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('CA', 'PR', 'N', 'Cancelado NO puede volver a Procesado Real');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PR', 'NP', 'N', 'Procesado Real NO puede volver a No Procesado');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PR', 'PV', 'N', 'Procesado Real NO puede volver a Procesado Virtual');
INSERT INTO PFIN_TRANSICION_ESTADO VALUES ('PV', 'NP', 'N', 'Procesado Virtual NO puede volver a No Procesado');

COMMENT ON TABLE PFIN_TRANSICION_ESTADO IS 'Control de transiciones válidas entre estados de pre-movimientos/movimientos';

-- =====================================================================================
-- ÍNDICES ÚNICOS PARA INTEGRIDAD ADICIONAL
-- =====================================================================================

-- Un pre-movimiento solo puede generar un movimiento
CREATE UNIQUE INDEX UQ_PFIN_PRE_MOV_MOVIMIENTO 
    ON PFIN_PRE_MOVIMIENTO (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO);

-- Solo puede haber un parámetro SYSTEM activo por empresa
CREATE UNIQUE INDEX UQ_PFIN_PARAMETRO_SYSTEM 
    ON PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, B_ACTIVO);

-- No puede haber conceptos duplicados en un pre-movimiento
-- (Ya está cubierto por la PK, pero se hace explícito)
CREATE UNIQUE INDEX UQ_PFIN_PRE_MOV_DET_CONCEPTO 
    ON PFIN_PRE_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_PRE_MOVIMIENTO, CVE_CONCEPTO);

CREATE UNIQUE INDEX UQ_PFIN_MOV_DET_CONCEPTO 
    ON PFIN_MOVIMIENTO_DET (CVE_GPO_EMPRESA, CVE_EMPRESA, ID_MOVIMIENTO, CVE_CONCEPTO);

-- =====================================================================================
-- COMENTARIOS SOBRE CONSTRAINTS CREADOS
-- =====================================================================================

-- H2 no soporta COMMENT ON CONSTRAINT para índices
-- Los comentarios están documentados en el script

-- =====================================================================================
-- NOTAS SOBRE IMPLEMENTACIÓN DE LÓGICA DE NEGOCIO
-- =====================================================================================

-- Nota: Algunos constraints complejos de lógica de negocio se implementarán 
-- en la capa de aplicación Java/Spring Boot para mayor flexibilidad:
--
-- 1. Validación de suma de conceptos = total (Trigger + Lógica Java)
-- 2. Validación de fechas hábiles contra PFIN_DIA_LIQUIDACION
-- 3. Control de transiciones de estado más complejas
-- 4. Validación de límites de crédito en tiempo real
-- 5. Cálculo automático de conceptos basado en PFIN_CAT_OPERACION_CONCEPTO