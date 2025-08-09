package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad que mantiene los saldos actuales por cuenta, concepto y divisa.
 * Esta es la tabla de control de saldos que se actualiza con cada movimiento definitivo.
 */
@Entity
@Table(name = "PFIN_SALDO")
@IdClass(PfinSaldoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinSaldo {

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

    /**
     * Saldo actual disponible
     */
    @Column(name = "SALDO_ACTUAL", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoActual = BigDecimal.ZERO;

    /**
     * Saldo bloqueado (comprometido pero no aplicado)
     */
    @Column(name = "SALDO_BLOQUEADO", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoBloqueado = BigDecimal.ZERO;

    /**
     * Saldo disponible = saldo_actual - saldo_bloqueado
     */
    @Column(name = "SALDO_DISPONIBLE", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    /**
     * Límite de crédito autorizado
     */
    @Column(name = "LIMITE_CREDITO", precision = 15, scale = 2)
    private BigDecimal limiteCredito = BigDecimal.ZERO;

    /**
     * Saldo promedio de los últimos 30 días
     */
    @Column(name = "SALDO_PROMEDIO", precision = 15, scale = 2)
    private BigDecimal saldoPromedio;

    /**
     * Saldo mínimo registrado en el período
     */
    @Column(name = "SALDO_MINIMO", precision = 15, scale = 2)
    private BigDecimal saldoMinimo;

    /**
     * Saldo máximo registrado en el período
     */
    @Column(name = "SALDO_MAXIMO", precision = 15, scale = 2)
    private BigDecimal saldoMaximo;

    /**
     * Fecha del último movimiento que afectó este saldo
     */
    @Column(name = "F_ULTIMO_MOVIMIENTO")
    private LocalDate fUltimoMovimiento;

    /**
     * ID del último movimiento que afectó este saldo
     */
    @Column(name = "ID_ULTIMO_MOVIMIENTO")
    private Long idUltimoMovimiento;

    /**
     * Número total de movimientos aplicados
     */
    @Column(name = "NUM_MOVIMIENTOS", nullable = false)
    private Integer numMovimientos = 0;

    /**
     * Fecha de corte para cálculos
     */
    @Column(name = "F_CORTE", nullable = false)
    private LocalDate fCorte = LocalDate.now();

    // Campos de control y auditoría

    @Column(name = "CVE_USUARIO_ULT_MOV", length = 20)
    private String cveUsuarioUltMov;

    @Column(name = "FH_ACTUALIZACION", nullable = false)
    private LocalDateTime fhActualizacion = LocalDateTime.now();

    @Column(name = "LOG_IP_ADDRESS", length = 45)
    private String logIpAddress;

    @Column(name = "LOG_OS_USER", length = 50)
    private String logOsUser;

    @Column(name = "LOG_HOST", length = 100)
    private String logHost;

    // Relaciones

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

    /**
     * Histórico de movimientos que han afectado este saldo
     */
    @OneToMany(mappedBy = "saldo", fetch = FetchType.LAZY)
    private List<PfinSaldoHistorico> historico;

    // Métodos de conveniencia

    /**
     * Verifica si el saldo es positivo
     */
    public boolean esPositivo() {
        return saldoActual != null && saldoActual.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Verifica si el saldo es negativo
     */
    public boolean esNegativo() {
        return saldoActual != null && saldoActual.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Verifica si el saldo está en cero
     */
    public boolean esZero() {
        return saldoActual != null && saldoActual.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Verifica si hay fondos suficientes para un retiro
     */
    public boolean tieneFondosSuficientes(BigDecimal monto) {
        if (monto == null || saldoDisponible == null) {
            return false;
        }
        
        BigDecimal saldoConCredito = saldoDisponible.add(limiteCredito != null ? limiteCredito : BigDecimal.ZERO);
        return saldoConCredito.compareTo(monto) >= 0;
    }

    /**
     * Calcula la capacidad de crédito disponible
     */
    public BigDecimal calcularCapacidadCredito() {
        if (limiteCredito == null) {
            return BigDecimal.ZERO;
        }
        
        if (saldoActual != null && saldoActual.compareTo(BigDecimal.ZERO) >= 0) {
            return limiteCredito; // Si el saldo es positivo, todo el límite está disponible
        } else {
            // Si el saldo es negativo, reducir el límite disponible
            BigDecimal saldoNegativo = saldoActual.abs();
            return limiteCredito.subtract(saldoNegativo).max(BigDecimal.ZERO);
        }
    }

    /**
     * Actualiza el saldo disponible basado en actual y bloqueado
     */
    public void recalcularSaldoDisponible() {
        if (saldoActual != null && saldoBloqueado != null) {
            saldoDisponible = saldoActual.subtract(saldoBloqueado);
        }
    }

    /**
     * Aplica un movimiento al saldo
     */
    public void aplicarMovimiento(BigDecimal importe, Long idMovimiento, String usuario) {
        if (importe == null) {
            return;
        }

        // Actualizar saldo actual
        if (saldoActual == null) {
            saldoActual = BigDecimal.ZERO;
        }
        saldoActual = saldoActual.add(importe);

        // Recalcular saldo disponible
        recalcularSaldoDisponible();

        // Actualizar estadísticas
        actualizarEstadisticas(saldoActual);

        // Registrar información del movimiento
        idUltimoMovimiento = idMovimiento;
        fUltimoMovimiento = LocalDate.now();
        cveUsuarioUltMov = usuario;
        numMovimientos = numMovimientos != null ? numMovimientos + 1 : 1;
        fhActualizacion = LocalDateTime.now();
    }

    /**
     * Actualiza las estadísticas de saldo (min, max, promedio)
     */
    private void actualizarEstadisticas(BigDecimal nuevoSaldo) {
        if (nuevoSaldo == null) {
            return;
        }

        // Actualizar mínimo
        if (saldoMinimo == null || nuevoSaldo.compareTo(saldoMinimo) < 0) {
            saldoMinimo = nuevoSaldo;
        }

        // Actualizar máximo
        if (saldoMaximo == null || nuevoSaldo.compareTo(saldoMaximo) > 0) {
            saldoMaximo = nuevoSaldo;
        }

        // El promedio se calculará mediante procesos batch separados
        // por eficiencia (no en tiempo real)
    }

    /**
     * Bloquea una cantidad del saldo
     */
    public boolean bloquearMonto(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (!tieneFondosSuficientes(monto)) {
            return false;
        }

        if (saldoBloqueado == null) {
            saldoBloqueado = BigDecimal.ZERO;
        }
        saldoBloqueado = saldoBloqueado.add(monto);
        recalcularSaldoDisponible();
        fhActualizacion = LocalDateTime.now();
        
        return true;
    }

    /**
     * Desbloquea una cantidad del saldo
     */
    public void desbloquearMonto(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        if (saldoBloqueado == null) {
            saldoBloqueado = BigDecimal.ZERO;
        }
        
        saldoBloqueado = saldoBloqueado.subtract(monto).max(BigDecimal.ZERO);
        recalcularSaldoDisponible();
        fhActualizacion = LocalDateTime.now();
    }

    /**
     * Obtiene descripción completa del estado del saldo
     */
    public String getDescripcionEstado() {
        StringBuilder desc = new StringBuilder();
        
        if (concepto != null && concepto.getDescConcepto() != null) {
            desc.append(concepto.getDescConcepto()).append(": ");
        }
        
        desc.append(String.format("$%s (Disp: $%s, Bloq: $%s)", 
                                saldoActual, saldoDisponible, saldoBloqueado));
        
        if (limiteCredito != null && limiteCredito.compareTo(BigDecimal.ZERO) > 0) {
            desc.append(String.format(", Crédito: $%s", calcularCapacidadCredito()));
        }
        
        return desc.toString();
    }

    /**
     * Verifica si el saldo requiere atención (negativo sin crédito suficiente)
     */
    public boolean requiereAtencion() {
        return esNegativo() && calcularCapacidadCredito().compareTo(BigDecimal.ZERO) <= 0;
    }
}