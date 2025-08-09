package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinMovimientoDet
 */
@Data
@EqualsAndHashCode
public class PfinMovimientoDetId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idMovimiento;
    private String cveConcepto;
    
    public PfinMovimientoDetId() {}
    
    public PfinMovimientoDetId(String cveGpoEmpresa, String cveEmpresa, 
                               Long idMovimiento, String cveConcepto) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.idMovimiento = idMovimiento;
        this.cveConcepto = cveConcepto;
    }
}