package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinCatOperacionConcepto
 */
@Data
@EqualsAndHashCode
public class PfinCatOperacionConceptoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private String cveOperacion;
    private String cveConcepto;
    
    public PfinCatOperacionConceptoId() {}
    
    public PfinCatOperacionConceptoId(String cveGpoEmpresa, String cveEmpresa, 
                                    String cveOperacion, String cveConcepto) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.cveOperacion = cveOperacion;
        this.cveConcepto = cveConcepto;
    }
}