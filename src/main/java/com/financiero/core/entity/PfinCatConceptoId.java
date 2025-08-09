package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinCatConcepto
 */
@Data
@EqualsAndHashCode
public class PfinCatConceptoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private String cveConcepto;
    
    public PfinCatConceptoId() {}
    
    public PfinCatConceptoId(String cveGpoEmpresa, String cveEmpresa, String cveConcepto) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.cveConcepto = cveConcepto;
    }
}