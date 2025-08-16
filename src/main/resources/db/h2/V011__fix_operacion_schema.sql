-- =====================================================================================
-- V011__fix_operacion_schema.sql
-- Corrección de esquema PFIN_CAT_OPERACION para compatibilidad JPA
-- =====================================================================================

-- Agregar columna B_ACTIVO (la entidad JPA la espera con este nombre)
-- Nota: La tabla tiene B_ACTIVA pero JPA espera B_ACTIVO
ALTER TABLE PFIN_CAT_OPERACION ADD COLUMN B_ACTIVO VARCHAR(1) DEFAULT 'S';

-- Copiar valores de B_ACTIVA a B_ACTIVO
UPDATE PFIN_CAT_OPERACION SET B_ACTIVO = B_ACTIVA;

-- Hacer B_ACTIVO NOT NULL
ALTER TABLE PFIN_CAT_OPERACION ALTER COLUMN B_ACTIVO SET NOT NULL;

-- Agregar constraint para B_ACTIVO
ALTER TABLE PFIN_CAT_OPERACION ADD CONSTRAINT CHK_PFIN_CAT_OPERACION_ACTIVO 
    CHECK (B_ACTIVO IN ('S', 'N'));

-- Agregar columna CVE_TIP_OPERACION (la entidad JPA la necesita)
-- Mapear desde CVE_AFECTA_SALDO: I=Incremento, D=Débito, N=No afecta
ALTER TABLE PFIN_CAT_OPERACION ADD COLUMN CVE_TIP_OPERACION VARCHAR(1);

-- Copiar y mapear valores de CVE_AFECTA_SALDO a CVE_TIP_OPERACION
UPDATE PFIN_CAT_OPERACION SET CVE_TIP_OPERACION = CVE_AFECTA_SALDO;

-- Hacer CVE_TIP_OPERACION NOT NULL
ALTER TABLE PFIN_CAT_OPERACION ALTER COLUMN CVE_TIP_OPERACION SET NOT NULL;

-- Agregar constraint para CVE_TIP_OPERACION
ALTER TABLE PFIN_CAT_OPERACION ADD CONSTRAINT CHK_PFIN_CAT_OPERACION_TIP_OP 
    CHECK (CVE_TIP_OPERACION IN ('I', 'D', 'N'));

-- Comentarios para documentar los cambios
COMMENT ON COLUMN PFIN_CAT_OPERACION.B_ACTIVO IS 'S=Activo, N=Inactivo (Campo requerido por JPA)';
COMMENT ON COLUMN PFIN_CAT_OPERACION.CVE_TIP_OPERACION IS 'I=Incrementa saldo, D=Débito saldo, N=No afecta (Campo requerido por JPA)';

-- Actualizar índice para incluir la nueva columna
CREATE INDEX IDX_PFIN_CAT_OPERACION_ACTIVO_JPA 
    ON PFIN_CAT_OPERACION (CVE_GPO_EMPRESA, CVE_EMPRESA, B_ACTIVO);

-- Log de cambios aplicados
INSERT INTO PFIN_PARAMETRO (CVE_GPO_EMPRESA, CVE_EMPRESA, CVE_MEDIO, TX_MEDIO, B_ACTIVO, F_CREACION, CVE_USUARIO_ACTUALIZACION)
VALUES ('001', '001', 'V011_FIX', 'PFIN_CAT_OPERACION schema fixed for JPA compatibility', 'S', CURRENT_DATE, 'SYSTEM');