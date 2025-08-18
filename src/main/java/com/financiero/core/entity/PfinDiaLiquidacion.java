package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Entidad que define el calendario operativo con fechas de liquidación.
 * Almacena fechas pre-calculadas para T+0, T+1, T+2, etc.
 */
@Entity
@Table(name = "PFIN_DIA_LIQUIDACION")
@IdClass(PfinDiaLiquidacionId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinDiaLiquidacion {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "F_INFORMACION", nullable = false)
    private LocalDate fechaInformacion;

    @Id
    @Column(name = "CVE_LIQUIDACION", length = 4, nullable = false)
    private String cveLiquidacion;

    @Column(name = "F_LIQUIDACION", nullable = false)
    private LocalDate fechaLiquidacion;

    @Column(name = "F_CREACION")
    private LocalDate fechaCreacion;

    @Column(name = "CVE_USUARIO_CREACION", length = 20)
    private String cveUsuarioCreacion;

    /**
     * Verifica si la fecha de liquidación es el mismo día
     */
    public boolean esTMas0() {
        return "T+0".equals(cveLiquidacion);
    }

    /**
     * Verifica si es liquidación de día siguiente
     */
    public boolean esTMas1() {
        return "T+1".equals(cveLiquidacion);
    }

    /**
     * Verifica si es liquidación de fin de mes
     */
    public boolean esFinDeMes() {
        return cveLiquidacion != null && cveLiquidacion.startsWith("FM");
    }

    /**
     * Calcula los días de diferencia entre fecha de información y liquidación
     */
    public long getDiasHastaLiquidacion() {
        if (fechaInformacion == null || fechaLiquidacion == null) {
            return 0;
        }
        return fechaInformacion.until(fechaLiquidacion).getDays();
    }

}