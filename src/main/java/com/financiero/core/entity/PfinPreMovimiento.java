package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad principal del sistema Core Financiero que representa un pre-movimiento.
 * Un pre-movimiento es una "intención de transacción" que no afecta saldos
 * hasta que se procesa y convierte en movimiento definitivo.
 */
@Entity
@Table(name = "PFIN_PRE_MOVIMIENTO")
@IdClass(PfinPreMovimientoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinPreMovimiento {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_PRE_MOVIMIENTO", nullable = false)
    private Long idPreMovimiento;

    // Campos principales de la transacción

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

    @Column(name = "ID_MOVIMIENTO")
    private Long idMovimiento;

    // Control de usuarios y estado

    @Column(name = "CVE_USUARIO", length = 20, nullable = false)
    private String cveUsuario;

    @Column(name = "CVE_USUARIO_CANCELA", length = 20)
    private String cveUsuarioCancela;

    /**
     * Estados: 'NP' = No Procesado, 'PV' = Procesado Virtual, 
     *         'PR' = Procesado Real, 'CA' = Cancelado
     */
    @Column(name = "SIT_PRE_MOVIMIENTO", length = 2, nullable = false)
    private String sitPreMovimiento = "NP";

    @Column(name = "NUM_PAGO_AMORTIZACION")
    private Integer numPagoAmortizacion;

    // Campos de auditoría

    @Column(name = "FH_REGISTRO", nullable = false)
    private LocalDateTime fhRegistro = LocalDateTime.now();

    @Column(name = "FH_ACTIVACION")
    private LocalDateTime fhActivacion;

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
     * Lista de conceptos que desglosan este pre-movimiento
     */
    @OneToMany(mappedBy = "preMovimiento", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PfinPreMovimientoDet> conceptos;

    /**
     * Movimiento definitivo generado cuando se procesa este pre-movimiento
     */
    @OneToOne(mappedBy = "preMovimientoOrigen", fetch = FetchType.LAZY)
    private PfinMovimiento movimientoGenerado;

    // Métodos de conveniencia para estados

    public boolean esNoProcesado() {
        return "NP".equals(sitPreMovimiento);
    }

    public boolean esProcesadoVirtual() {
        return "PV".equals(sitPreMovimiento);
    }

    public boolean esProcesadoReal() {
        return "PR".equals(sitPreMovimiento);
    }

    public boolean esCancelado() {
        return "CA".equals(sitPreMovimiento);
    }

    public boolean puedeModificarse() {
        return esNoProcesado();
    }

    public boolean puedeProcesarse() {
        return esNoProcesado() || esProcesadoVirtual();
    }

    public boolean puedeCancelarse() {
        return !esCancelado();
    }

    // Métodos de validación de transiciones de estado

    public boolean puedeTransicionarA(String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.equals(sitPreMovimiento)) {
            return false;
        }

        switch (sitPreMovimiento) {
            case "NP":
                return "PV".equals(nuevoEstado) || "PR".equals(nuevoEstado) || "CA".equals(nuevoEstado);
            case "PV":
                return "PR".equals(nuevoEstado) || "CA".equals(nuevoEstado);
            case "PR":
                return "CA".equals(nuevoEstado);
            case "CA":
                return false; // Un pre-movimiento cancelado no puede cambiar de estado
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
                .map(PfinPreMovimientoDet::getImpConcepto)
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
     * Verifica si el pre-movimiento ya fue procesado
     */
    public boolean fueProcesado() {
        return idMovimiento != null;
    }

    /**
     * Obtiene descripción legible del estado
     */
    public String getDescripcionEstado() {
        switch (sitPreMovimiento) {
            case "NP": return "No Procesado";
            case "PV": return "Procesado Virtual";
            case "PR": return "Procesado Real";
            case "CA": return "Cancelado";
            default: return "Estado Desconocido";
        }
    }
}