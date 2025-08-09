package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinParametro
 */
@Data
@EqualsAndHashCode
public class PfinParametroId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private String cveParametro;
    
    public PfinParametroId() {}
    
    public PfinParametroId(String cveGpoEmpresa, String cveEmpresa, String cveParametro) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.cveParametro = cveParametro;
    }
}