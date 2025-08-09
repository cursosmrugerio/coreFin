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
    private LocalDate fecha;
    
    public PfinDiaLiquidacionId() {}
    
    public PfinDiaLiquidacionId(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.fecha = fecha;
    }
}