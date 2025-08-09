package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clave compuesta para PfinDiaFestivo
 */
@Data
@EqualsAndHashCode
public class PfinDiaFestivoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private LocalDate fecha;
    
    public PfinDiaFestivoId() {}
    
    public PfinDiaFestivoId(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.fecha = fecha;
    }
}