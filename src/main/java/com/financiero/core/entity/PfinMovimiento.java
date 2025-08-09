package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad que representa un movimiento definitivo en el sistema.
 * Los movimientos son el resultado del procesamiento de pre-movimientos
 * y SÍ afectan los saldos de las cuentas.
 */
@Entity
@Table(name = "PFIN_MOVIMIENTO")
@IdClass(PfinMovimientoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinMovimiento {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_MOVIMIENTO", nullable = false)
    private Long idMovimiento;

    // Referencia al pre-movimiento origen
    @Column(name = "ID_PRE_MOVIMIENTO", nullable = false)
    private Long idPreMovimiento;

    // Campos principales de la transacción (copiados del pre-movimiento)

    @Column(name = "ID_CUENTA", nullable = false)
    private Long idCuenta;

    @Column(name = "ID_PRESTAMO")
    private Long idPrestamo;

    @Column(name = "CVE_DIVISA", length = 3, nullable = false)
    private String cveDivisa = "MXN";

    @Column(name = "F_OPERACION", nullable = false)
    private LocalDate fOperacion;

    @Column(name = "F_LIQUIDACION", nullable = false)
    private LocalDate fLiquidacion;

    @Column(name = "F_APLICACION")
    private LocalDate fAplicacion;

    @Column(name = "CVE_OPERACION", length = 20, nullable = false)
    private String cveOperacion;

    @Column(name = "CVE_MERCADO", length = 20)
    private String cveMercado = "NORMAL";

    @Column(name = "CVE_MEDIO", length = 20)
    private String cveMedio;

    // Campos monetarios

    @Column(name = "IMP_NETO", precision = 15, scale = 2, nullable = false)
    private BigDecimal impNeto;

    @Column(name = "PREC_OPERACION", precision = 10, scale = 4)
    private BigDecimal precOperacion = BigDecimal.ZERO;

    @Column(name = "TIPO_CAMBIO", precision = 10, scale = 4)
    private BigDecimal tipoCambio = BigDecimal.ONE;

    // Referencias y notas

    @Column(name = "ID_REFERENCIA")
    private Long idReferencia;

    @Column(name = "TX_NOTA", length = 500)
    private String txNota;

    @Column(name = "TX_REFERENCIA", length = 100)
    private String txReferencia;

    @Column(name = "ID_GRUPO")
    private Long idGrupo;

    // Control de usuarios y estado

    @Column(name = "CVE_USUARIO", length = 20, nullable = false)
    private String cveUsuario;

    @Column(name = "CVE_USUARIO_CANCELA", length = 20)
    private String cveUsuarioCancela;

    /**
     * Estados: 'PV' = Procesado Virtual (reversible), 
     *         'PR' = Procesado Real (definitivo), 'CA' = Cancelado
     */
    @Column(name = "SIT_MOVIMIENTO", length = 2, nullable = false)
    private String sitMovimiento = "PV";

    @Column(name = "NUM_PAGO_AMORTIZACION")
    private Integer numPagoAmortizacion;

    // Campos de auditoría

    @Column(name = "FH_REGISTRO", nullable = false)
    private LocalDateTime fhRegistro = LocalDateTime.now();

    @Column(name = "FH_ACTIVACION", nullable = false)
    private LocalDateTime fhActivacion = LocalDateTime.now();

    @Column(name = "LOG_IP_ADDRESS", length = 45)
    private String logIpAddress;

    @Column(name = "LOG_OS_USER", length = 50)
    private String logOsUser;

    @Column(name = "LOG_HOST", length = 100)
    private String logHost;

    // Relaciones

    /**
     * Relación con la operación que define el tipo de transacción
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_OPERACION", referencedColumnName = "CVE_OPERACION", insertable = false, updatable = false)
    })
    private PfinCatOperacion operacion;

    /**
     * Pre-movimiento que originó este movimiento
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "CVE_GPO_EMPRESA", referencedColumnName = "CVE_GPO_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "CVE_EMPRESA", referencedColumnName = "CVE_EMPRESA", insertable = false, updatable = false),
        @JoinColumn(name = "ID_PRE_MOVIMIENTO", referencedColumnName = "ID_PRE_MOVIMIENTO", insertable = false, updatable = false)
    })
    private PfinPreMovimiento preMovimientoOrigen;

    /**
     * Lista de conceptos que desglosan este movimiento
     */
    @OneToMany(mappedBy = "movimiento", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PfinMovimientoDet> conceptos;

    /**
     * Registros históricos de saldos generados por este movimiento
     */
    @OneToMany(mappedBy = "movimiento", fetch = FetchType.LAZY)
    private List<PfinSaldoHistorico> registrosSaldoHistorico;

    // Métodos de conveniencia para estados

    public boolean esProcesadoVirtual() {
        return "PV".equals(sitMovimiento);
    }

    public boolean esProcesadoReal() {
        return "PR".equals(sitMovimiento);
    }

    public boolean esCancelado() {
        return "CA".equals(sitMovimiento);
    }

    public boolean esReversible() {
        return esProcesadoVirtual();
    }

    public boolean esDefinitivo() {
        return esProcesadoReal();
    }

    public boolean puedeCancelarse() {
        return !esCancelado();
    }

    // Métodos de validación de transiciones

    public boolean puedeTransicionarA(String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.equals(sitMovimiento)) {
            return false;
        }

        switch (sitMovimiento) {
            case "PV":
                return "PR".equals(nuevoEstado) || "CA".equals(nuevoEstado);
            case "PR":
                return "CA".equals(nuevoEstado);
            case "CA":
                return false; // Un movimiento cancelado no puede cambiar de estado
            default:
                return false;
        }
    }

    // Métodos de negocio

    /**
     * Calcula el total de conceptos para validar consistencia
     */
    public BigDecimal calcularTotalConceptos() {
        if (conceptos == null || conceptos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return conceptos.stream()
                .map(PfinMovimientoDet::getImpConcepto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Valida que la suma de conceptos coincida con el importe neto
     */
    public boolean validarCuadreConceptos() {
        if (impNeto == null) {
            return false;
        }
        BigDecimal totalConceptos = calcularTotalConceptos();
        return impNeto.compareTo(totalConceptos) == 0;
    }

    /**
     * Obtiene descripción legible del estado
     */
    public String getDescripcionEstado() {
        switch (sitMovimiento) {
            case "PV": return "Procesado Virtual";
            case "PR": return "Procesado Real";
            case "CA": return "Cancelado";
            default: return "Estado Desconocido";
        }
    }

    /**
     * Verifica si este movimiento afecta saldos
     */
    public boolean afectaSaldos() {
        return esProcesadoReal() && operacion != null && !operacion.noAfectaSaldo();
    }

    /**
     * Obtiene el signo del movimiento según el tipo de operación
     */
    public int getSignoMovimiento() {
        if (operacion == null) {
            return 0;
        }
        
        if (operacion.esIngreso()) {
            return 1; // Los ingresos suman al saldo
        } else if (operacion.esDebito()) {
            return -1; // Los débitos restan al saldo
        } else {
            return 0; // No afecta saldo
        }
    }

    /**
     * Calcula el impacto en el saldo (considerando signo)
     */
    public BigDecimal calcularImpactoSaldo() {
        if (!afectaSaldos() || impNeto == null) {
            return BigDecimal.ZERO;
        }
        
        int signo = getSignoMovimiento();
        return impNeto.multiply(BigDecimal.valueOf(signo));
    }
}