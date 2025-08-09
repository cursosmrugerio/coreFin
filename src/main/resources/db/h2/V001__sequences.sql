-- =====================================================================================
-- V001__sequences.sql
-- Core Financiero - Secuencias para IDs únicos
-- 
-- Propósito: Crear las secuencias necesarias para generar identificadores únicos
-- en las tablas principales del sistema financiero.
-- =====================================================================================

-- Secuencia para PFIN_MOVIMIENTO
-- Genera identificadores únicos para movimientos definitivos
CREATE SEQUENCE SQ01_PFIN_MOVIMIENTO
    START WITH 1
    INCREMENT BY 1
    MINVALUE 1
    MAXVALUE 999999999999999
    CACHE 20;

-- Secuencia para PFIN_PRE_MOVIMIENTO  
-- Genera identificadores únicos para pre-movimientos (intenciones de transacción)
CREATE SEQUENCE SQ01_PFIN_PRE_MOVIMIENTO
    START WITH 1
    INCREMENT BY 1
    MINVALUE 1
    MAXVALUE 999999999999999
    CACHE 20;

-- Secuencia para ID_CUENTA
-- Genera identificadores únicos para cuentas de clientes
CREATE SEQUENCE SQ01_ID_CUENTA
    START WITH 100001
    INCREMENT BY 1
    MINVALUE 100001
    MAXVALUE 999999999999999
    CACHE 20;