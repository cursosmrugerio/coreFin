package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa el detalle de conceptos de un movimiento definitivo.
 * Cada movimiento se desglosa en uno o más conceptos específicos
 * (capital, intereses, IVA, comisiones, etc.) que SÍ afectan los saldos.
 */
@Entity
@Table(name = "PFIN_MOVIMIENTO_DET")
@IdClass(PfinMovimientoDetId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinMovimientoDet {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_MOVIMIENTO", nullable = false)
    private Long idMovimiento;

    @Id
    @Column(name = "CVE_CONCEPTO", length = 20, nullable = false)
    private String cveConcepto;

    /**
     * Importe específico de este concepto que afecta saldos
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

    /**
     * Cuenta específica afectada por este concepto
     */
    @Column(name = "ID_CUENTA_AFECTADA", nullable = false)
    private Long idCuentaAfectada;

    /**
     * Saldo anterior antes de aplicar este concepto
     */
    @Column(name = "SALDO_ANTERIOR", precision = 15, scale = 2)
    private BigDecimal saldoAnterior;

    /**
     * Nuevo saldo después de aplicar este concepto
     */
    @Column(name = "SALDO_NUEVO", precision = 15, scale = 2)
    private BigDecimal saldoNuevo;

    @Column(name = "F_APLICACION", nullable = false)
    private LocalDate fAplicacion = LocalDate.now();

    @Column(name = "CVE_USUARIO_APLICACION", length = 20, nullable = false)
    private String cveUsuarioAplicacion;

    // Relaciones

    /**
     * Movimiento al que pertenece este concepto
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "ID_MOVIMIENTO", referencedColumnName = "ID_MOVIMIENTO", insertable = false, updatable = false)
    })
    private PfinMovimiento movimiento;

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
     * Verifica si el importe es positivo (incrementa saldo)
     */
    public boolean esIncremento() {
        return impConcepto != null && impConcepto.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Verifica si el importe es negativo (disminuye saldo)
     */
    public boolean esDecremento() {
        return impConcepto != null && impConcepto.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Obtiene el valor absoluto del importe
     */
    public BigDecimal getImporteAbsoluto() {
        return impConcepto != null ? impConcepto.abs() : BigDecimal.ZERO;
    }

    /**
     * Calcula el impacto real en el saldo considerando el signo
     */
    public BigDecimal calcularImpactoSaldo() {
        if (impConcepto == null || concepto == null || movimiento == null) {
            return BigDecimal.ZERO;
        }

        // El impacto depende del tipo de operación del movimiento
        int signoMovimiento = movimiento.getSignoMovimiento();
        return impConcepto.multiply(BigDecimal.valueOf(signoMovimiento));
    }

    /**
     * Calcula la diferencia entre saldo nuevo y anterior
     */
    public BigDecimal calcularDiferenciaSaldo() {
        if (saldoNuevo == null || saldoAnterior == null) {
            return BigDecimal.ZERO;
        }
        return saldoNuevo.subtract(saldoAnterior);
    }

    /**
     * Verifica si los saldos son consistentes con el importe
     */
    public boolean validarConsistenciaSaldos() {
        BigDecimal diferencia = calcularDiferenciaSaldo();
        BigDecimal impactoEsperado = calcularImpactoSaldo();
        
        return diferencia.compareTo(impactoEsperado) == 0;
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
     * Obtiene descripción completa del concepto incluyendo impacto en saldo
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
            if (esIncremento()) {
                desc.append(" (incrementa saldo)");
            } else if (esDecremento()) {
                desc.append(" (disminuye saldo)");
            }
        }
        
        if (txNota != null && !txNota.trim().isEmpty()) {
            desc.append(" (").append(txNota).append(")");
        }
        
        return desc.toString();
    }

    /**
     * Obtiene resumen del impacto en saldo
     */
    public String getResumenImpactoSaldo() {
        if (saldoAnterior == null || saldoNuevo == null) {
            return "Saldos no disponibles";
        }
        
        return String.format("Saldo: $%s → $%s (Δ: $%s)", 
                           saldoAnterior, saldoNuevo, calcularDiferenciaSaldo());
    }
}