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
    private String cvePais;
    private LocalDate fechaFestivo;
    
    public PfinDiaFestivoId() {}
    
    public PfinDiaFestivoId(String cveGpoEmpresa, String cveEmpresa, String cvePais, LocalDate fechaFestivo) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.cvePais = cvePais;
        this.fechaFestivo = fechaFestivo;
    }
}