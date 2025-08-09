package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinPreMovimientoDet
 */
@Data
@EqualsAndHashCode
public class PfinPreMovimientoDetId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idPreMovimiento;
    private String cveConcepto;
    
    public PfinPreMovimientoDetId() {}
    
    public PfinPreMovimientoDetId(String cveGpoEmpresa, String cveEmpresa, 
                                 Long idPreMovimiento, String cveConcepto) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.idPreMovimiento = idPreMovimiento;
        this.cveConcepto = cveConcepto;
    }
}