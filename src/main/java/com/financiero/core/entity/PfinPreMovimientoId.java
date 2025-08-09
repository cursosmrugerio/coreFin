package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinPreMovimiento
 */
@Data
@EqualsAndHashCode
public class PfinPreMovimientoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idPreMovimiento;
    
    public PfinPreMovimientoId() {}
    
    public PfinPreMovimientoId(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.idPreMovimiento = idPreMovimiento;
    }
}