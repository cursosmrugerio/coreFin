package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinCatOperacion
 */
@Data
@EqualsAndHashCode
public class PfinCatOperacionId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private String cveOperacion;
    
    public PfinCatOperacionId() {}
    
    public PfinCatOperacionId(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.cveOperacion = cveOperacion;
    }
}