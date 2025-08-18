package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Clave compuesta para PfinSaldo
 */
@Data
@EqualsAndHashCode
public class PfinSaldoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private LocalDate fFoto;
    private Long idCuenta;
    private String cveDivisa;
    private String cveConcepto;
    
    public PfinSaldoId() {}
    
    public PfinSaldoId(String cveGpoEmpresa, String cveEmpresa, LocalDate fFoto, 
                       Long idCuenta, String cveDivisa, String cveConcepto) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.fFoto = fFoto;
        this.idCuenta = idCuenta;
        this.cveDivisa = cveDivisa;
        this.cveConcepto = cveConcepto;
    }
}