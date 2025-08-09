package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa el detalle de conceptos de un pre-movimiento.
 * Cada pre-movimiento se desglosa en uno o más conceptos específicos
 * (capital, intereses, IVA, comisiones, etc.).
 */
@Entity
@Table(name = "PFIN_PRE_MOVIMIENTO_DET")
@IdClass(PfinPreMovimientoDetId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinPreMovimientoDet {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_PRE_MOVIMIENTO", nullable = false)
    private Long idPreMovimiento;

    @Id
    @Column(name = "CVE_CONCEPTO", length = 20, nullable = false)
    private String cveConcepto;

    /**
     * Importe específico de este concepto
     */
    @Column(name = "IMP_CONCEPTO", precision = 15, scale = 2, nullable = false)
    private BigDecimal impConcepto;

    /**
     * Descripción específica de este concepto
     */
    @Column(name = "TX_NOTA", length = 500)
    private String txNota;

    /**
     * Porcentaje que representa este concepto del total
     */
    @Column(name = "PORCENTAJE", precision = 5, scale = 2)
    private BigDecimal porcentaje;

    /**
     * Monto base sobre el cual se calculó este concepto
     */
    @Column(name = "IMP_BASE_CALCULO", precision = 15, scale = 2)
    private BigDecimal impBaseCalculo;

    @Column(name = "F_CREACION", nullable = false)
    private LocalDate fCreacion = LocalDate.now();

    @Column(name = "CVE_USUARIO_CREACION", length = 20, nullable = false)
    private String cveUsuarioCreacion;

    // Relaciones

    /**
     * Pre-movimiento al que pertenece este concepto
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "ID_PRE_MOVIMIENTO", referencedColumnName = "ID_PRE_MOVIMIENTO", insertable = false, updatable = false)
    })
    private PfinPreMovimiento preMovimiento;

    /**
     * Concepto que define el tipo de este detalle
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_CONCEPTO", referencedColumnName = "CVE_CONCEPTO", insertable = false, updatable = false)
    })
    private PfinCatConcepto concepto;

    // Métodos de conveniencia

    /**
     * Verifica si el importe es positivo (cargo)
     */
    public boolean esCargo() {
        return impConcepto != null && impConcepto.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Verifica si el importe es negativo (abono/descuento)
     */
    public boolean esAbono() {
        return impConcepto != null && impConcepto.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Obtiene el valor absoluto del importe
     */
    public BigDecimal getImporteAbsoluto() {
        return impConcepto != null ? impConcepto.abs() : BigDecimal.ZERO;
    }

    /**
     * Calcula el porcentaje que representa respecto a un total dado
     */
    public BigDecimal calcularPorcentaje(BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0 || impConcepto == null) {
            return BigDecimal.ZERO;
        }
        return impConcepto.multiply(new BigDecimal("100")).divide(total, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Verifica si este concepto fue calculado automáticamente
     */
    public boolean fueCalculadoAutomaticamente() {
        return porcentaje != null && impBaseCalculo != null;
    }

    /**
     * Obtiene descripción completa del concepto incluyendo el importe
     */
    public String getDescripcionCompleta() {
        StringBuilder desc = new StringBuilder();
        
        if (concepto != null && concepto.getDescConcepto() != null) {
            desc.append(concepto.getDescConcepto());
        } else {
            desc.append(cveConcepto);
        }
        
        if (impConcepto != null) {
            desc.append(": $").append(impConcepto);
        }
        
        if (txNota != null && !txNota.trim().isEmpty()) {
            desc.append(" (").append(txNota).append(")");
        }
        
        return desc.toString();
    }
}