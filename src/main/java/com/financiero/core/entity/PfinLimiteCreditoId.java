package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinLimiteCredito
 */
@Data
@EqualsAndHashCode
public class PfinLimiteCreditoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idCuenta;
    private String cveDivisa;
    
    public PfinLimiteCreditoId() {}
    
    public PfinLimiteCreditoId(String cveGpoEmpresa, String cveEmpresa, 
                               Long idCuenta, String cveDivisa) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.idCuenta = idCuenta;
        this.cveDivisa = cveDivisa;
    }
}