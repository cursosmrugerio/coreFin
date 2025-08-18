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
    @Column(name = "F_FOTO", nullable = false)
    private LocalDate fFoto;

    @Id
    @Column(name = "CVE_CONCEPTO", length = 10, nullable = false)
    private String cveConcepto;

    /**
     * Saldo actual disponible
     */
    @Column(name = "SDO_EFECTIVO", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoActual = BigDecimal.ZERO;

    /**
     * Saldo bloqueado (comprometido pero no aplicado)
     */
    @Column(name = "SDO_BLOQUEADO", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoBloqueado = BigDecimal.ZERO;

    /**
     * Saldo disponible = saldo_actual - saldo_bloqueado
     */
    @Column(name = "SDO_DISPONIBLE", precision = 15, scale = 2, nullable = false)
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    /**
     * Saldo por vencer
     */
    @Column(name = "SDO_POR_VENCER", precision = 15, scale = 2)
    private BigDecimal saldoPorVencer = BigDecimal.ZERO;

    /**
     * Saldo vencido
     */
    @Column(name = "SDO_VENCIDO", precision = 15, scale = 2)
    private BigDecimal saldoVencido = BigDecimal.ZERO;

    /**
     * Límite de crédito autorizado
     */
    @Column(name = "LIM_CREDITO", precision = 15, scale = 2)
    private BigDecimal limiteCredito = BigDecimal.ZERO;

    /**
     * Número de movimientos del día
     */
    @Column(name = "NUM_MOVIMIENTOS_DIA")
    private Integer numMovimientosDia = 0;

    /**
     * Importe de movimientos del día
     */
    @Column(name = "IMP_MOVIMIENTOS_DIA", precision = 15, scale = 2)
    private BigDecimal impMovimientosDia = BigDecimal.ZERO;

    // Campos removidos para coincidir con esquema SQL

    /**
     * Fecha del último movimiento que afectó este saldo
     */
    @Column(name = "F_ULTIMO_MOVIMIENTO")
    private LocalDate fUltimoMovimiento;

    // Campo removido para coincidir con esquema SQL

    // Campo removido para coincidir con esquema SQL

    // Campo removido para coincidir con esquema SQL

    // Campos de control y auditoría

    @Column(name = "CVE_USUARIO_ACTUALIZACION", length = 20)
    private String cveUsuarioActualizacion;

    @Column(name = "FH_ACTUALIZACION")
    private LocalDateTime fhActualizacion;

    // Campos de log removidos para coincidir con esquema SQL

    // Relaciones removidas temporalmente para simplificar el esquema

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
        
        return saldoDisponible.compareTo(monto) >= 0;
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
    public void aplicarMovimiento(BigDecimal importe, String usuario) {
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

        // Registrar información del movimiento
        fUltimoMovimiento = LocalDate.now();
        cveUsuarioActualizacion = usuario;
        fhActualizacion = LocalDateTime.now();
    }

    // Método removido - estadísticas no están en el esquema actual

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
        
        desc.append(String.format("$%s (Disp: $%s, Bloq: $%s)", 
                                saldoActual, saldoDisponible, saldoBloqueado));
        
        return desc.toString();
    }

    /**
     * Verifica si el saldo requiere atención (negativo sin crédito suficiente)
     */
    public boolean requiereAtencion() {
        return esNegativo();
    }

    /**
     * Calcula la capacidad de crédito disponible
     */
    public BigDecimal calcularCapacidadCredito() {
        if (limiteCredito == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal capacidad = limiteCredito;
        
        // Si el saldo es negativo, se reduce la capacidad disponible
        if (saldoDisponible != null && saldoDisponible.compareTo(BigDecimal.ZERO) < 0) {
            capacidad = capacidad.add(saldoDisponible); // saldoDisponible es negativo, por eso sumamos
        }
        
        return capacidad.max(BigDecimal.ZERO);
    }
}