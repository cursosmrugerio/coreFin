package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clave compuesta para PfinSaldoHistorico
 */
@Data
@EqualsAndHashCode
public class PfinSaldoHistoricoId implements Serializable {
    
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idCuenta;
    private String cveDivisa;
    private String cveConcepto;
    private Long idMovimiento;
    
    public PfinSaldoHistoricoId() {}
    
    public PfinSaldoHistoricoId(String cveGpoEmpresa, String cveEmpresa, Long idCuenta, 
                                String cveDivisa, String cveConcepto, Long idMovimiento) {
        this.cveGpoEmpresa = cveGpoEmpresa;
        this.cveEmpresa = cveEmpresa;
        this.idCuenta = idCuenta;
        this.cveDivisa = cveDivisa;
        this.cveConcepto = cveConcepto;
        this.idMovimiento = idMovimiento;
    }
}