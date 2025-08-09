package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que mantiene el histórico de todos los cambios en saldos.
 * Cada movimiento genera un registro en esta tabla para auditoría completa.
 */
@Entity
@Table(name = "PFIN_SALDO_HISTORICO")
@IdClass(PfinSaldoHistoricoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinSaldoHistorico {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_CUENTA", nullable = false)
    private Long idCuenta;

    @Id
    @Column(name = "CVE_DIVISA", length = 3, nullable = false)
    private String cveDivisa = "MXN";

    @Id
    @Column(name = "CVE_CONCEPTO", length = 20, nullable = false)
    private String cveConcepto;

    @Id
    @Column(name = "ID_MOVIMIENTO", nullable = false)
    private Long idMovimiento;

    /**
     * Saldo anterior antes del movimiento
     */
    @Column(name = "SALDO_ANTERIOR", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoAnterior;

    /**
     * Saldo después del movimiento
     */
    @Column(name = "SALDO_POSTERIOR", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoPosterior;

    /**
     * Importe del movimiento que causó el cambio
     */
    @Column(name = "IMPORTE_MOVIMIENTO", precision = 15, scale = 2, nullable = false)
    private BigDecimal importeMovimiento;

    /**
     * Tipo de operación: 'C' = Cargo, 'A' = Abono
     */
    @Column(name = "TIPO_OPERACION", length = 1, nullable = false)
    private String tipoOperacion;

    /**
     * Descripción del movimiento
     */
    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    /**
     * Fecha en que se aplicó el movimiento
     */
    @Column(name = "F_APLICACION", nullable = false)
    private LocalDate fAplicacion;

    /**
     * Fecha y hora exacta de la aplicación
     */
    @Column(name = "FH_APLICACION", nullable = false)
    private LocalDateTime fhAplicacion = LocalDateTime.now();

    /**
     * Usuario que aplicó el movimiento
     */
    @Column(name = "CVE_USUARIO", length = 20, nullable = false)
    private String cveUsuario;

    /**
     * Número secuencial del movimiento en la cuenta
     */
    @Column(name = "NUM_SECUENCIA", nullable = false)
    private Integer numSecuencia;

    /**
     * Estado del saldo después del movimiento: 'A' = Activo, 'I' = Inactivo
     */
    @Column(name = "ESTADO_SALDO", length = 1, nullable = false)
    private String estadoSaldo = "A";

    // Campos adicionales de auditoría

    @Column(name = "LOG_IP_ADDRESS", length = 45)
    private String logIpAddress;

    @Column(name = "LOG_OS_USER", length = 50)
    private String logOsUser;

    @Column(name = "LOG_HOST", length = 100)
    private String logHost;

    // Relaciones

    /**
     * Saldo actual al que pertenece este histórico
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "ID_CUENTA", referencedColumnName = "ID_CUENTA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_DIVISA", referencedColumnName = "CVE_DIVISA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_CONCEPTO", referencedColumnName = "CVE_CONCEPTO", insertable = false, updatable = false)
    })
    private PfinSaldo saldo;

    /**
     * Movimiento que generó este cambio en el saldo
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "ID_MOVIMIENTO", referencedColumnName = "ID_MOVIMIENTO", insertable = false, updatable = false)
    })
    private PfinMovimiento movimiento;

    /**
     * Concepto que define el tipo de saldo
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
     * Calcula la diferencia entre saldo posterior y anterior
     */
    public BigDecimal calcularDiferencia() {
        if (saldoPosterior == null || saldoAnterior == null) {
            return BigDecimal.ZERO;
        }
        return saldoPosterior.subtract(saldoAnterior);
    }

    /**
     * Verifica si el movimiento incrementó el saldo
     */
    public boolean esIncremento() {
        return "A".equals(tipoOperacion) || 
               (importeMovimiento != null && importeMovimiento.compareTo(BigDecimal.ZERO) > 0);
    }

    /**
     * Verifica si el movimiento decrementó el saldo
     */
    public boolean esDecremento() {
        return "C".equals(tipoOperacion) || 
               (importeMovimiento != null && importeMovimiento.compareTo(BigDecimal.ZERO) < 0);
    }

    /**
     * Verifica la consistencia del registro histórico
     */
    public boolean esConsistente() {
        BigDecimal diferencia = calcularDiferencia();
        
        // La diferencia debe ser igual al importe del movimiento
        return diferencia.compareTo(importeMovimiento) == 0;
    }

    /**
     * Obtiene el signo del movimiento
     */
    public String getSignoMovimiento() {
        if (esIncremento()) {
            return "+";
        } else if (esDecremento()) {
            return "-";
        } else {
            return "=";
        }
    }

    /**
     * Obtiene descripción completa del cambio
     */
    public String getDescripcionCompleta() {
        StringBuilder desc = new StringBuilder();
        
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            desc.append(descripcion);
        } else if (concepto != null && concepto.getDescConcepto() != null) {
            desc.append(concepto.getDescConcepto());
        } else {
            desc.append("Mov. ").append(cveConcepto);
        }
        
        desc.append(String.format(" - %s$%s (Saldo: $%s → $%s)", 
                                getSignoMovimiento(), 
                                importeMovimiento.abs(),
                                saldoAnterior, 
                                saldoPosterior));
        
        return desc.toString();
    }

    /**
     * Verifica si este es el primer movimiento de la cuenta
     */
    public boolean esPrimerMovimiento() {
        return numSecuencia != null && numSecuencia == 1;
    }

    /**
     * Obtiene resumen del impacto
     */
    public String getResumenImpacto() {
        String impacto = esIncremento() ? "INCREMENTO" : 
                        esDecremento() ? "DECREMENTO" : "SIN CAMBIO";
        
        return String.format("%s: $%s (Sec: %d)", 
                           impacto, importeMovimiento, numSecuencia);
    }

    /**
     * Verifica si el saldo quedó en negativo después del movimiento
     */
    public boolean saldoQuedoNegativo() {
        return saldoPosterior != null && saldoPosterior.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Verifica si el saldo cambió de negativo a positivo o viceversa
     */
    public boolean cambioSignoSaldo() {
        if (saldoAnterior == null || saldoPosterior == null) {
            return false;
        }
        
        boolean anteriorNegativo = saldoAnterior.compareTo(BigDecimal.ZERO) < 0;
        boolean posteriorNegativo = saldoPosterior.compareTo(BigDecimal.ZERO) < 0;
        
        return anteriorNegativo != posteriorNegativo;
    }
}