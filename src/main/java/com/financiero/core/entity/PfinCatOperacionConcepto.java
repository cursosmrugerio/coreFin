package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que define la configuración automática de conceptos para cada operación.
 * Permite que el sistema genere automáticamente los conceptos apropiados
 * según el tipo de operación.
 */
@Entity
@Table(name = "PFIN_CAT_OPERACION_CONCEPTO")
@IdClass(PfinCatOperacionConceptoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinCatOperacionConcepto {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_OPERACION", length = 20, nullable = false)
    private String cveOperacion;

    @Id
    @Column(name = "CVE_CONCEPTO", length = 20, nullable = false)
    private String cveConcepto;

    /**
     * Estado activo/inactivo de esta configuración
     */
    @Column(name = "B_ACTIVO", length = 1, nullable = false)
    private String bActivo = "S";

    /**
     * Porcentaje que representa este concepto del total de la operación
     */
    @Column(name = "PORCENTAJE", precision = 5, scale = 2, nullable = false)
    private BigDecimal porcentaje;

    /**
     * Orden de procesamiento de este concepto
     */
    @Column(name = "ORDEN", nullable = false)
    private Integer orden;

    /**
     * Fórmula de cálculo automático (ej: "SUBTOTAL * 0.16" para IVA)
     */
    @Column(name = "FORMULA_CALCULO", length = 200)
    private String formulaCalculo;

    /**
     * Si se aplica automáticamente al crear la operación
     */
    @Column(name = "B_AUTOMATICO", length = 1, nullable = false)
    private String bAutomatico = "S";

    /**
     * Monto fijo para conceptos que no se calculan por porcentaje
     */
    @Column(name = "MONTO_FIJO", precision = 15, scale = 4)
    private BigDecimal montoFijo;

    @Column(name = "F_CREACION", nullable = false)
    private LocalDate fCreacion;

    @Column(name = "CVE_USUARIO_CREACION", length = 20, nullable = false)
    private String cveUsuarioCreacion;

    // Relaciones con las entidades padre

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_OPERACION", referencedColumnName = "CVE_OPERACION", insertable = false, updatable = false)
    })
    private PfinCatOperacion operacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_CONCEPTO", referencedColumnName = "CVE_CONCEPTO", insertable = false, updatable = false)
    })
    private PfinCatConcepto concepto;

    // Métodos de conveniencia

    public boolean isActivo() {
        return "S".equals(bActivo);
    }

    public boolean esAutomatico() {
        return "S".equals(bAutomatico);
    }

    public boolean tieneFormula() {
        return formulaCalculo != null && !formulaCalculo.trim().isEmpty();
    }

    /**
     * Calcula el monto de este concepto basado en el total de la operación
     * @param montoTotal el monto total de la operación
     * @return el monto calculado para este concepto
     */
    public BigDecimal calcularMonto(BigDecimal montoTotal) {
        if (montoTotal == null || porcentaje == null) {
            return BigDecimal.ZERO;
        }
        return montoTotal.multiply(porcentaje).divide(new BigDecimal("100"));
    }
}