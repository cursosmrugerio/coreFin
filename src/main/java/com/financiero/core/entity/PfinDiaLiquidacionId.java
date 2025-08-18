package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clave compuesta para PfinDiaLiquidacion
 */
@Data
@EqualsAndHashCode
public class PfinDiaLiquidacionId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private LocalDate fechaInformacion;
    private String cveLiquidacion;
    
    public PfinDiaLiquidacionId() {}
    
    public PfinDiaLiquidacionId(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaInformacion, String cveLiquidacion) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.fechaInformacion = fechaInformacion;
        this.cveLiquidacion = cveLiquidacion;
    }
}