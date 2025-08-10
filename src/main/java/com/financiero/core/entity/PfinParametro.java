package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Entity
@Table(name = "PFIN_PARAMETRO")
@IdClass(PfinParametroId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinParametro {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_PARAMETRO", length = 50, nullable = false)
    private String cveParametro;

    @Column(name = "TX_VALOR", length = 200)
    private String txValor;

    @Column(name = "TX_DESCRIPCION", length = 500)
    private String txDescripcion;

    @Column(name = "SIT_PARAMETRO", length = 1, nullable = false)
    private String sitParametro = "A";

    @Column(name = "FH_ACTUALIZACION")
    private LocalDateTime fhActualizacion;
}